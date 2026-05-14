package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class PersonType(
    @SerialName(value = "name") val name: String?,
    @SerialName(value = "email") val email: EmailType?,
    @SerialName(value = "link") val link: LinkType?,
) {
    class Builder {
        var name: String? = null
        var email: EmailType? = null
        var link: LinkType? = null

        fun build() = PersonType(name, email, link)
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun personType(init: PersonType.Builder.() -> Unit) = PersonType.Builder().apply(init).build()
