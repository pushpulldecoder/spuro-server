package sh.recompile.spuro.module.export

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.dataStructure.repository.location.LocationRepository
import java.time.OffsetDateTime
import kotlin.getValue


class ExportManager: KoinComponent {
    val locationRepository: LocationRepository by inject()

    fun export(
        device: String,
        provider: String,
        start: OffsetDateTime,
        end: OffsetDateTime
    ) {
//        locationRepository.getDataPointCount()

    }
}