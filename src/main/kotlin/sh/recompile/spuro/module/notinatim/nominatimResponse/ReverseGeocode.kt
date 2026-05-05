package sh.recompile.spuro.module.notinatim.nominatimResponse

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class ReverseGeocodeResponse(
    @SerialName(value = "place_id") val placeId: Long,
    @SerialName(value = "licence") val licence: String,
    @SerialName(value = "osm_type") val osmType: String,
    @SerialName(value = "osm_id") val osmId: Long,
    @SerialName(value = "lat") val latitude: Double,
    @SerialName(value = "lon") val longitude: Double,
    @SerialName(value = "category") val category: String,
    @SerialName(value = "type") val type: String,
    @SerialName(value = "place_rank") val placeRank: Long,
    @SerialName(value = "importance") val importance: Double,
    @SerialName(value = "addresstype") val addressType: String,
    @SerialName(value = "name") val name: String?,
    @SerialName(value = "display_name") val displayName: String?,
    @SerialName(value = "address") val address: NominatimAddress,
    @SerialName(value = "boundingbox") val boundingBox: List<Double>,
)

@Serializable
data class NominatimAddress(
    @SerialName(value = "house_number") val houseNumber: Int,
    @SerialName(value = "road") val road: String,
    @SerialName(value = "city") val city: String,
    @SerialName(value = "county") val county: String,
    @SerialName(value = "state_district") val stateDistrict: String,
    @SerialName(value = "state") val state: String,
    @SerialName(value = "postcode") val postalCode: String,
    @SerialName(value = "country") val country: String,
    @SerialName(value = "country_code") val countryCode: String,
)


