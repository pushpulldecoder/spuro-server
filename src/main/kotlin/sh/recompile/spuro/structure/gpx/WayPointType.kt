package sh.recompile.spuro.structure.gpx

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import java.time.OffsetDateTime
import kotlin.collections.set
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Serializable
data class WayPointType(
    @SerialName(value = "lat") val latitude: LatitudeType,
    @SerialName(value = "lng") val longitude: LongitudeType,
    @SerialName(value = "ele") val elevation: Double? = null,
    @Serializable(OffsetDateTimeSerializer::class) @SerialName(value = "time") val time: OffsetDateTime? = null,
    @SerialName(value = "magvar") val magneticVariation: DegreesType? = null,
    @SerialName(value = "geoidheight") val geoIdHeight: Double? = null,
    @SerialName(value = "name") val name: String? = null,
    @SerialName(value = "cmt") val comment: String? = null,
    @SerialName(value = "desc") val description: String? = null,
    @SerialName(value = "src") val source: String? = null,
    @SerialName(value = "link") val links: List<LinkType>? = null,
    @SerialName(value = "sym") val symbol: String? = null,
    @SerialName(value = "type") val type: List<String>? = null,
    @SerialName(value = "fixType") val fixType: FixType?,
    @SerialName(value = "sat") val satelliteCount: Int?,
    @SerialName(value = "hdop") val hDop: Double? = null,
    @SerialName(value = "vdop") val vDop: Double? = null,
    @SerialName(value = "pdop") val pDop: Double? = null,
    @SerialName(value = "ageofdgpsdata") val ageOfDGpsData: Double? = null,
    @SerialName(value = "dgpsid") val dGpsStationType: DGpsStationType? = null,
    @SerialName(value = "extensions") val extensions: Map<String, String>? = null,
) {
    @OptIn(ExperimentalUuidApi::class)
    class Builder {
        var latitude: LatitudeType? = null
        var longitude: LongitudeType? = null
        var elevation: Double? = 0.0
        var time: OffsetDateTime? = null
        var magneticVariation: DegreesType? = null
        var geoIdHeight: Double? = null
        var name: String? = null
        var comment: String? = null
        var description: String? = null
        var source: String? = null
        var links: MutableList<LinkType> = mutableListOf()
            private set
        var symbol: String? = null
        var type: MutableList<String> = mutableListOf()
            private set
        var fixType: FixType? = null
        var satelliteCount: Int? = null
        var hDop: Double? = null
        var vDop: Double? = null
        var pDop: Double? = null
        var ageOfDGpsData: Double? = null
        var dGpsStationType: DGpsStationType? = null
        var extensions: MutableMap<String, String> = mutableMapOf()
            private set

        fun addLink(link: LinkType) = this.links.add(link)
        fun addLinks(links: List<LinkType>) = this.links.addAll(links)
        fun removeLink(link: LinkType) = this.links.remove(link)
        fun clearLinks() = this.links.clear()

        fun addType(type: String) = this.type.add(type)
        fun addTypes(types: List<String>) = this.type.addAll(types)
        fun removeType(type: String) = this.type.remove(type)
        fun clearTypes() = this.type.clear()

        fun addExtension(key: String, value: String) {
            this.extensions[key] = value
        }
        fun addExtensions(extensions: Map<String, String>) = this.extensions.putAll(extensions)
        fun removeExtension(key: String, value: String) = extensions.remove(key)
        fun clearExtensions() = extensions.clear()
        fun addIdExtension(value: Long) = addExtension(Extension.Id.name1, value.toString())
        fun addSpeedExtension(value: Double) = addExtension(Extension.Speed.name1, value.toString())
        fun addAccuracyExtension(value: Double) = addExtension(Extension.Accuracy.name1, value.toString())
        fun addBatteryExtension(value: Double) = addExtension(Extension.Battery.name1, value.toString())
        fun addIsChargingExtension(value: Boolean) = addExtension(Extension.IsCharging.name1, value.toString())


        fun build(): WayPointType {
            check(latitude != null) { "WayPointType::lat must be set" }
            check(longitude != null) { "WayPointType::lng must be set" }

            return WayPointType(
                latitude = latitude!!,
                longitude = longitude!!,
                elevation = elevation,
                time = time,
                magneticVariation = magneticVariation,
                geoIdHeight = geoIdHeight,
                name = name,
                comment = comment,
                description = description,
                source = source,
                links = links.ifEmpty { null },
                symbol = symbol,
                type = type.ifEmpty { null },
                fixType = fixType,
                satelliteCount = satelliteCount,
                hDop = hDop,
                vDop = vDop,
                pDop = pDop,
                ageOfDGpsData = ageOfDGpsData,
                dGpsStationType = dGpsStationType,
                extensions = extensions.ifEmpty { null },
            )
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun buildWayPointType(init: WayPointType.Builder.() -> Unit) = WayPointType.build(init)

