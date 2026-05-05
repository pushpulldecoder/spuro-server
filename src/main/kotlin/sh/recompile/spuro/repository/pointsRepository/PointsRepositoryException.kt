package sh.recompile.spuro.repository.pointsRepository


open class PointsRepositoryException(override val message: String) : RuntimeException()

class UniqueBeaconTimestampException(timestamp: String, beacon: String?) :
    PointsRepositoryException(message = "Entry at $timestamp ${if (beacon == null) "" else "from $beacon "}already exists.")

