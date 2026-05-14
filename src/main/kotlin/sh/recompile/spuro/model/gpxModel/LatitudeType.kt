package sh.recompile.spuro.model.gpxModel

import kotlinx.serialization.Serializable


@Serializable
data class LatitudeType(
    val value: Double
) {
    init {
        require(value in -90.0..90.0) { "Invalid latitude value $value" }
    }

    class Builder {
        var value: Double = 0.0

        fun build(): LatitudeType {
            check(value in -90.0..90.0) { "Invalid latitude value $value" }
            return LatitudeType(value)
        }
    }

    companion object {
        fun build(init: Builder.() -> Unit) = Builder().apply(init).build()
    }
}

fun buildLatitudeType(init: LatitudeType.Builder.() -> Unit) = LatitudeType.build(init)
