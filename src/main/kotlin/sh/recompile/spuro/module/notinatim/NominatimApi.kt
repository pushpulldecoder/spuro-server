package sh.recompile.spuro.module.notinatim

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.request
import io.ktor.http.URLProtocol
import io.ktor.http.parameters
import io.ktor.http.path
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.component.KoinComponent
import sh.recompile.spuro.module.notinatim.nominatimResponse.ReverseGeocodeResponse


class NominatimApi : KoinComponent {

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
