package sh.recompile.spuro.model.gpxModel


enum class FixType(name: String) {
    FixNone(name = "none"),
    Fix2D(name = "2d"),
    Fix3D(name = "3d"),
    FixDGps(name = "dgps"),
    FixPPS(name = "pps")
}

