package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.Serializable


@Serializable
data class DegreesType(
    val value: Double
) {
    init {
        require(value in 0.0..< 360.0) { "DegreesType must belong to [0.0, 360.0]" }
    }

    class Builder {
        var value: Double = 0.0

        fun build(): DegreesType {
            check(value in 0.0..< 360.0) { "DegreesType must belong to [0.0, 360.0]" }
            return DegreesType(value)
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun buildDegreesType(init: DegreesType.Builder.() -> Unit) = DegreesType.build(init)
