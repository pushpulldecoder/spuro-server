package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.Serializable


@Serializable
data class EmailType(
    val id: String,
    val domain: String,
) {
    class Builder {
        var id: String? = null
        var domain: String? = null

        fun build(): EmailType {
            checkNotNull(id) { "Id cannot be null" }
            checkNotNull(domain) { "Domain cannot be null" }

            return EmailType(id!!, domain!!)
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun emailType(init: EmailType.Builder.() -> Unit) = EmailType.Builder().apply(init).build()
