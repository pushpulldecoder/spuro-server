package sh.recompile.spuro.service.geocoder

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import sh.recompile.spuro.module.notinatim.NominatimApi
import sh.recompile.spuro.module.notinatim.nominatimResponse.ReverseGeocodeResponse
import kotlin.time.Duration.Companion.seconds


@Inject
class GeocoderService(
    private val nominatimApi: NominatimApi
) {
    private val cache = mutableMapOf<Pair<Double, Double>, ReverseGeocodeResponse>()

    suspend fun getAddress(
        latitude: Double,
        longitude: Double,
    ): String? {
        if (Pair(latitude, longitude) in cache) return cache[Pair(latitude, longitude)]!!.displayName

        val reverseGeocodeResponse = nominatimApi.reverseGeocode(latitude, longitude)
        cache[Pair(latitude, longitude)] = reverseGeocodeResponse


//      !!!  Nominatim requirement
        delay(1.seconds)

        return reverseGeocodeResponse.displayName
    }
}
