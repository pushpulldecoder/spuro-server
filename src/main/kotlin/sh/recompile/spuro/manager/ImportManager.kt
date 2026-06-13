package sh.recompile.spuro.manager

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Document
import com.fleeksoft.ksoup.parser.Parser
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.api.v1.UnprocessableEntity
import sh.recompile.spuro.model.importModel.GpxTrackExtendedPoint
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class ImportManager : KoinComponent {
    val pointsRepository: IPointsRepository by inject()

    fun importFromGpsLoggerGpx(userId: Uuid, dataByteArray: ByteArray, beacon: String?): Result<Unit> {
        try {
            val dataString = dataByteArray.toString(Charsets.US_ASCII)
            val doc: Document = Ksoup.parse(dataString, parser = Parser.xmlParser())

            val trackSegments = doc.getElementsByTag("trkseg")
            val pointStageableList = trackSegments.flatMap { trackSegment ->
                val trackPoints = trackSegment.getElementsByTag("trkpt")
                trackPoints.map { trackPoint ->
                    val gpxTrackPoint = GpxTrackExtendedPoint(trackPoint, beacon)
                    val pointStageableResult = gpxTrackPoint.adaptToExtendedPoint(userId)
                    pointStageableResult.getOrNull()
                }
            }.filterNotNull()
            if(pointStageableList.isEmpty()) return Result.failure(UnprocessableEntity())
            val result = pointsRepository.putPointStageable(pointStageableList)
            return result
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.failure(UnprocessableEntity())
        }
    }
}

