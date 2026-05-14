package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.extensions.serializer.OffsetDateTimeSerializer
import java.time.OffsetDateTime


@Serializable
class Metadata (
    @SerialName(value = "name") val name: String?,
    @SerialName(value = "desc") val description: String?,
    @SerialName(value = "author") val author: PersonType?,
    @SerialName(value = "copyright") val copyright: CopyrightType?,
    @SerialName(value = "link") val link: List<LinkType>,
    @SerialName(value = "time") @Serializable(with = OffsetDateTimeSerializer::class) val time: OffsetDateTime?,
    @SerialName(value = "keywords") val keywords: String?,
    @SerialName(value = "bounds") val bounds: BoundType?,
    @SerialName(value = "extensions") val extensions: Map<String, String>
) {
    class Builder {
        var name: String? = null
        var description: String? = null
        var author: PersonType? = null
        var copyright: CopyrightType? = null
        var link: MutableList<LinkType> = mutableListOf()
        var time : OffsetDateTime? = null
        var keywords: String? = null
        var bounds: BoundType? = null
        var extensions: MutableMap<String, String> = mutableMapOf()

        fun build(): Metadata {
            return Metadata(
                name = name,
                description = description,
                author = author,
                copyright = copyright,
                link = link,
                time = time,
                keywords = keywords,
                bounds = bounds,
                extensions = extensions
            )
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun metadata(init: Metadata.Builder.() -> Unit) = Metadata.build(init)
