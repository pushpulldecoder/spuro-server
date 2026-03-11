package sh.recompile.spuro.module.scheduler

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.quartz.*
import sh.recompile.spuro.dataStructure.repository.location.LocationRepository


@DisallowConcurrentExecution
class LocationStagingToSTJob : Job, KoinComponent {

    val locationRepository: LocationRepository by inject()

    override fun execute(context: JobExecutionContext) {
        try {

            val locationStagingDataList = locationRepository.getAllLocation()
            val spaceTimeDataList = locationStagingDataList.map { it.toSpaceTimeData() }

            locationRepository.putSTData(spaceTimeDataList)
            locationRepository.deleteLocationStagingData(idList = locationStagingDataList.map { it.id })

        } catch (e: JobExecutionException) {
            e.printStackTrace()
        }
    }

    companion object {
        const val NAME = "LocationStagingToSTJob"
        const val GROUP = "ST"

        val JOB_KEY = JobKey(NAME, GROUP)
        val TRIGGER_KEY = TriggerKey(NAME, GROUP)
    }
}

