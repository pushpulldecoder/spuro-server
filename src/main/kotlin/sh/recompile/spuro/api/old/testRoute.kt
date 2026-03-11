package sh.recompile.spuro.api.old

import io.ktor.server.routing.*
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
fun Route.testRoute() {
//    val userRepository: UserRepository by inject()
//    val locationRepository: LocationRepository by inject()
//    val tokerRepository: ApiKeyRepository by inject()
//
//    val jobScheduler: JobScheduler by inject()
//
//    val json = Json
//
//    val userId = "67e50752-8acd-4400-8f3a-02d361218883"
//
//    get("test/ping") {
//        this.call.respond(HttpStatusCode.OK)
//    }
//
//    authenticate(SpuroAuthenticator.AUTH_BASIC, SpuroAuthenticator.AUTH_API_KEY) {
//        post("test/testST") {
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val gpsLoggerData: GpsLoggerData = try {
//                    val a: GpsLoggerData = json.decodeFromString(string = this.call.receiveText())
//                    println(a)
//                    a
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    this.call.respond(HttpStatusCode.UnsupportedMediaType)
//                    return@post
//                }
//
////                trackLocationRepository.putLocationST(userId, gpsLoggerData)
//
//                this.call.respond(HttpStatusCode.OK)
//            }
//
//
//        }
//
//        get("test/testSTget") {
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val a = dbTransactionBlocking {
////                    val spaceTimeDataQuery = SpaceTimeTable
////                        .selectAll()
//////                        .where { SpaceTimeTable.userId eq userId and SpaceTimeTable.coordinate.inEnvelope(PGbox2d(Point(-84.0, 42.0), Point(-82.0, 43.0)), 4326, 4326) }
////                        .where { SpaceTimeTable.userId eq userId and SpaceTimeTable.coordinate.inEnvelope(PGbox2d(Point(-84.0, 12.0), Point(25.0, 43.0)), 4326, 4326) }
//
////                    println(spaceTimeDataQuery.prepareSQL(this))
//
//                    val spaceTimeResult = SpaceTimeTable
//                        .selectAll()
////                        .where { SpaceTimeTable.userId eq userId and SpaceTimeTable.coordinate.inEnvelope(PGbox2d(Point(-84.0, 42.0), Point(-82.0, 43.0)), 4326, 4326) }
////                        .where { SpaceTimeTable.userId eq userId and SpaceTimeTable.coordinate.inEnvelope(PGbox2d(Point(-84.0, 12.0), Point(25.0, 43.0)), 4326, 4326) }
//                        .where { (SpaceTimeTable.userId eq userId) and (SpaceTimeTable.coordinate within STEnvelope(PGbox2d(Point(-84.0, 12.0), Point(25.0, 43.0)), 4326, 4326)) }
//                        .map {
//                            it[SpaceTimeTable.coordinate]
//                        }
//
////                    val coordinate = spaceTimeResult[SpaceTimeTable.coordinate]
////                    println("coordinate")
//
//                    spaceTimeResult
//                }
//                this.call.respond(HttpStatusCode.OK, a)
//            }
//
//            this.call.respond(HttpStatusCode.OK)
//        }
//    }
//
//    //    val gpx1 = Jpx
//    val gpx = GPX.read(Path("./server/src/main/kotlin/sh/recompile/spuro/test/file_01.gpx")).adapt()
//
//    val trackSegment = gpx.trackList[0].trackSegmentList[0]
//    var i = 0
//
//    get("test/LocationRouteLatest") {
//        val wayPoint = trackSegment.wayPointList[(i % trackSegment.wayPointList.size / 2) + (trackSegment.wayPointList.size / 2)]
//        i += 1
//
//        val locationStagingData = LocationStagingData(
//            id = 0,
//            userId = Uuid.random(),
//            provider = "test_provider",
//            device = "test_device",
//            latitude = wayPoint.latitude,
//            longitude = wayPoint.longitude,
//            timestamp = OffsetDateTime.ofInstant(wayPoint.time!!.toJavaInstant(), ZoneId.systemDefault())
//        )
//
//        this.call.respond(HttpStatusCode.OK, locationStagingData)
//    }
//
//    get("test/LocationData24Hours") {
//
//        val locationStagingDataList = trackSegment
//            .wayPointList
//            .take(trackSegment.wayPointList.size / 2)
//            .map { wayPoint ->
//                LocationStagingData(
//                    id = 0,
//                    userId = Uuid.random(),
//                    provider = "test_provider",
//                    device = "test_device",
//                    latitude = wayPoint.latitude,
//                    longitude = wayPoint.longitude,
//                    timestamp = OffsetDateTime.ofInstant(wayPoint.time!!.toJavaInstant(), ZoneId.systemDefault())
//                )
//            }
//
//        this.call.respond(HttpStatusCode.OK, locationStagingDataList)
//    }
//
//    post("test/generateLiveData") {
//        val jpx = GPX.read(Path("./server/src/main/kotlin/sh/recompile/spuro/test/file_01.gpx"))
//
//        val totalSeconds = jpx
//            .tracks
//            ?.firstOrNull()
//            ?.segments
//            ?.firstOrNull()
//            ?.toList()
//            ?.size ?: 0
//
//        var battery = 98.0f
//        val startTime = OffsetDateTime.now()
//        var timeAdd = 0L
//
//        jpx
//            .tracks
//            ?.firstOrNull()
//            ?.segments
//            ?.firstOrNull()
//            ?.forEach { wayPoint ->
//
//                repeat(1) {
//                    val locationStagingData = LocationStagingData(
//                        id = 0,
//                        userId = Uuid.random(),
//                        provider = "test_provider",
//                        device = "test_device",
//                        latitude = wayPoint.latitude.toDouble(),
//                        longitude = wayPoint.longitude.toDouble(),
//                        altitude = wayPoint.elevation?.get()?.toFloat(),
//                        speed = wayPoint.speed.getOrNull()?.toFloat(),
//                        direction = null,
//                        accuracy = null,
//                        timestamp = startTime.plusSeconds(timeAdd),
//                        batteryPercent = battery,
//                        isCharging = false,
//                    )
//
//                    locationRepository.putLocation(userId = Uuid.parseHexDash(userId), locationStagingData = locationStagingData)
//                }
//
//                battery -= 0.1f
//                timeAdd += 1
//            }
//
//        this.call.respond(HttpStatusCode.OK)
//    }
//
//    post("test/generateHistoricalData") {
//        repeat(20) {
//            val jpx = GPX.read(Path("./server/src/main/kotlin/sh/recompile/spuro/test/file_01.gpx"))
//
//            var battery = 98.0f
//            val startTime = OffsetDateTime.now().minusDays(it * 3.toLong())
//            var timeAdd = 0L
//
//            jpx
//                .tracks
//                ?.firstOrNull()
//                ?.segments
//                ?.firstOrNull()
//                ?.forEach { wayPoint ->
//
//                    repeat(1) {
//                        val locationStagingData = LocationStagingData(
//                            id = 0,
//                            userId = Uuid.random(),
//                            provider = "test_provider",
//                            device = "test_device",
//                            latitude = wayPoint.latitude.toDouble(),
//                            longitude = wayPoint.longitude.toDouble(),
//                            altitude = wayPoint.elevation?.get()?.toFloat(),
//                            speed = wayPoint.speed.getOrNull()?.toFloat(),
//                            direction = null,
//                            accuracy = null,
//                            timestamp = startTime.plusSeconds(timeAdd).plusNanos(Random.nextLong(1000000000)),
//                            batteryPercent = battery,
//                            isCharging = false,
//                        )
//
//                        locationRepository.putLocation(userId = Uuid.parseHexDash(userId), locationStagingData = locationStagingData)
//                    }
//
//                    battery -= 0.1f
//                    timeAdd += 1
//                }
//
//        }
//
//        this.call.respond(HttpStatusCode.OK)
//    }
//
//    post("test/locationToSt") {
//        jobScheduler.stagingToSTTransferTest()
//        call.respond(jobScheduler.schedule5second.toString())
//    }
}

//      2025-09-26T17%3A31%3A55.451495-04%3A00