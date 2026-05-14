package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class CopyrightType(
    @SerialName(value = "author") val author: String,
    @SerialName(value = "year") val year: Int?,
    @SerialName(value = "license") val license: String?,
) {
    class Builder {
        var author: String? = null
        var year: Int? = null
        var license: String? = null

        fun build(): CopyrightType {
            checkNotNull(author) { "CopyrightType::author must not be null" }

            return CopyrightType(
                author = author!!,
                year = year,
                license = license
            )
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun copyrightType(init: CopyrightType.Builder.() -> Unit) = CopyrightType.build(init)
