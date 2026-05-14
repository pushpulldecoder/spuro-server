package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.Serializable


@Serializable
data class DGpsStationType(
    val value: Int
) {
    init {
        require(value in 0..1023) { "Value should belongs to [0, 1023]" }
    }

    class Builder {
        var value: Int = 0

        fun build(): DGpsStationType {
            check(value in 0..1023) { "Value should belongs to [0, 1023]" }
            return DGpsStationType(value)
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun dGpsStationType(init: DGpsStationType.Builder.() -> Unit) = DGpsStationType.build(init)
