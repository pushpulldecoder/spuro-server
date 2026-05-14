package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.Serializable


@Serializable
data class LongitudeType(
    val value: Double
) {

    init {
        require(value in -180.0..< 180.0) { "Invalid longitude value $value" }
    }

    class Builder {
        var value: Double = 0.0

        fun build(): LongitudeType {
            check(value in -180.0..< 180.0) { "Invalid longitude value $value" }
            return LongitudeType(value)
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun buildLongitudeType(init: LongitudeType.Builder.() -> Unit) = LongitudeType.build(init)
