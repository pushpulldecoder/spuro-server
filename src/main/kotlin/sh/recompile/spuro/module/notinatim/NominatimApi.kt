package sh.recompile.spuro.module.notinatim

import dev.zacsweers.metro.Inject
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import sh.recompile.spuro.module.notinatim.nominatimResponse.ReverseGeocodeResponse


@Inject
class NominatimApi {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    isLenient = true
                    ignoreUnknownKeys = true
                }
            )
        }
    }

    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
    ): ReverseGeocodeResponse {
        val request = client.get {
            url {
                protocol = NOMINATIM_PROTOCOL
                host = NOMINATIM_HOST
                path("reverse")
                parameters.append("format", "jsonv2")
                parameters.append("lat", "$latitude")
                parameters.append("lon", "$longitude")
                parameters.append("zoom", "18")
                parameters.append("addressdetails", "1")
                parameters.append("layer", "address")
            }
        }

        println(request)
        println(request.request.toString())

        val reverseGeocodeResponse: ReverseGeocodeResponse  = request.body()

        return reverseGeocodeResponse
    }

    companion object {
        val NOMINATIM_PROTOCOL = URLProtocol.HTTPS
        const val NOMINATIM_HOST = "nominatim.openstreetmap.org"
    }
}
