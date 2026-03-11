package sh.recompile.spuro.dataStructure.repository.location

import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.dataStructure.table.dbTransactionBlocking
import sh.recompile.spuro.database.table.*
import sh.recompile.spuro.extensions.postgis.dateTimeToDateChar2
import sh.recompile.spuro.extensions.postgis.setPoint
import java.time.OffsetDateTime
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
class LocationRepositoryImpl : KoinComponent, LocationRepository {
    val database: Database by inject()

    override fun putLocation(userId: Uuid, locationStagingData: LocationStagingData) = dbTransactionBlocking(db = database) {
//        !!! Have some better way to handle timestamp unique constraint
        PointsStagingTable.insertIgnore { locationStagingTable ->
            locationStagingTable[PointsStagingTable.userId] = userId

//            locationStagingTable[PointsStagingTable.provider] = locationStagingData.provider
//            locationStagingTable[PointsStagingTable.device] = locationStagingData.device

            locationStagingTable[PointsStagingTable.altitude] = locationStagingData.altitude

            locationStagingTable[PointsStagingTable.speed] = locationStagingData.speed
            locationStagingTable[PointsStagingTable.direction] = locationStagingData.direction

            locationStagingTable[PointsStagingTable.accuracy] = locationStagingData.accuracy

            locationStagingTable[PointsStagingTable.timestamp] = locationStagingData.timestamp

            locationStagingTable[PointsStagingTable.batteryPercent] = locationStagingData.batteryPercent
            locationStagingTable[PointsStagingTable.isCharging] = locationStagingData.isCharging
        }

        Unit
    }

    override fun getAllLocation(): List<LocationStagingData> = dbTransactionBlocking {
        val locationStagingDataList = PointsStagingTable
            .selectAll()
            .map { resultRow -> LocationStagingData(resultRow) }

        locationStagingDataList
    }

    override fun getLocationLatest(uuid: Uuid): LocationStagingData? = dbTransactionBlocking(db = database, readOnly = true) {

        val maxTimestampQuery = PointsStagingTable.timestamp.max()

        val latestTimestampResult = PointsStagingTable
            .select(maxTimestampQuery)
            .where { PointsStagingTable.userId eq uuid }
            .firstOrNull()
            ?.get(maxTimestampQuery)

        latestTimestampResult ?: return@dbTransactionBlocking null

        val resultRow = PointsStagingTable
            .selectAll()
            .where { PointsStagingTable.timestamp eq latestTimestampResult }
            .firstOrNull()

        resultRow ?: return@dbTransactionBlocking null

        val locationStagingData = LocationStagingData(resultRow)

        return@dbTransactionBlocking locationStagingData
    }

    override fun getLocationDataBetweenTime(
        uuid: Uuid,
        startTimestamp: OffsetDateTime,
        endTimestamp: OffsetDateTime
    ): List<LocationStagingData> = dbTransactionBlocking(db = database, readOnly = true) {
        val locationStagingDataList = PointsStagingTable
            .selectAll()
            .where { (PointsStagingTable.timestamp lessEq endTimestamp) and (PointsStagingTable.timestamp greater startTimestamp) }
            .map { LocationStagingData(it) }

        val spaceTimeDataList = PointsTable
            .selectAll()
            .where { (PointsTable.timestamp lessEq endTimestamp) and (PointsTable.timestamp greater startTimestamp) }
            .map { SpaceTimeData(it).toLocationStagingData() }

        (locationStagingDataList + spaceTimeDataList).sortedBy { it.timestamp }
    }

    override fun getLocation24Hours(uuid: Uuid): List<LocationStagingData>? = dbTransactionBlocking(db = database, readOnly = true) {

        val currentTime = OffsetDateTime.now().minusHours(2L)

        val locationStagingDataListResult = try {
            PointsStagingTable
                .selectAll()
                .where { PointsStagingTable.userId eq uuid and PointsStagingTable.timestamp.between(currentTime.minusDays(2L), currentTime) }
                .toList()
        } catch (e: Exception) {
            println(e.toString())
            return@dbTransactionBlocking null
        }
        val locationStagingDataList = locationStagingDataListResult.map { resultRow ->
            LocationStagingData(resultRow)
        }

        locationStagingDataList
    }

    override fun getDataPointCount(userId: Uuid, startTimestamp: OffsetDateTime, endTimestamp: OffsetDateTime): Map<LocalDate, Long> = dbTransactionBlocking(readOnly = true) {

        val dataPointCountMap = PointsTable
            .select(
                dateTimeToDateChar2(PointsTable.timestamp),
                PointsTable.id.count()
            )
            .where { PointsTable.userId eq userId }
            .groupBy(dateTimeToDateChar2(PointsTable.timestamp))
            .associate { resultRow ->
                val date = LocalDate.parse(resultRow[dateTimeToDateChar2(PointsTable.timestamp)]!!)
                Pair(date, resultRow[PointsTable.id.count()])

            }

        return@dbTransactionBlocking dataPointCountMap
    }

    override fun getDataPointByDate(userId: Uuid, date: OffsetDateTime): List<DeviceProviderLocationData> = dbTransactionBlocking(readOnly = true, db = database) {
        val spaceTimeDataList = PointsTable
            .selectAll()
            .where { (PointsTable.userId eq userId) and (PointsTable.timestamp greaterEq date) and (PointsTable.timestamp less date.plusDays(1L)) }
            .map { SpaceTimeData(it) }

        val deviceProviderPoints = mutableMapOf<Pair<String?, String?>, MutableList<STPoint>>()
        spaceTimeDataList.forEach { spaceTimeData ->
            val list = deviceProviderPoints[Pair(spaceTimeData.device, spaceTimeData.provider)] ?: mutableListOf()
            list.add(STPoint(spaceTimeData))
            deviceProviderPoints[Pair(spaceTimeData.device, spaceTimeData.provider)] = list
        }

        return@dbTransactionBlocking deviceProviderPoints.map {
            DeviceProviderLocationData(
                device = it.key.first,
                provider = it.key.second,
                pointsCount = it.value.size,
                points = it.value
            )
        }
    }

    override fun getSTPoints(
        userId: Uuid,
        startTimestamp: OffsetDateTime,
        endTimestamp: OffsetDateTime,
        device: String,
        provider: String
    ): List<DeviceProviderLocationData> {
        TODO("Not yet implemented")
    }

    override fun deleteLocationStagingData(idList: List<Long>) = dbTransactionBlocking {
        PointsStagingTable.deleteWhere { PointsStagingTable.id inList idList }
        Unit
    }

    override fun putSTData(spaceTimeDataList: List<SpaceTimeData>) = dbTransactionBlocking {
        spaceTimeDataList.forEach { spaceTimeData ->
            PointsTable.insert { spaceTimeTable ->
                spaceTimeTable[PointsTable.userId] = spaceTimeData.userId

                spaceTimeTable.setPoint(column = PointsTable.coordinate, value = spaceTimeData.coordinate)
                spaceTimeTable[PointsTable.accuracy] = spaceTimeData.accuracy
                spaceTimeTable[PointsTable.accuracy] = spaceTimeData.accuracy

                spaceTimeTable[PointsTable.timestamp] = spaceTimeData.timestamp

                spaceTimeTable[PointsTable.speed] = spaceTimeData.speed
                spaceTimeTable[PointsTable.direction] = spaceTimeData.direction

//                spaceTimeTable[SpaceTimeTable.provider] = spaceTimeData.provider
//                spaceTimeTable[SpaceTimeTable.device] = spaceTimeData.device
            }
        }
    }
}

