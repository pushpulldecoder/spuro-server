package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class LinkType(
    @SerialName(value = "href") val href: String,
    @SerialName(value = "text") val text: String?,
    @SerialName(value = "type") val type: String?,
) {
    class Builder {
        var href: String? = null
        var text: String? = null
        var type: String? = null

        fun build(): LinkType {
            checkNotNull(href)
            return LinkType(href!!, text, type)
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun linkType(init: LinkType.Builder.() -> Unit) = LinkType.Builder().apply(init).build()
