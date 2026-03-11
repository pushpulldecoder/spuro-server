package sh.recompile.spuro.repository.pointsRepository


open class PointsRepositoryException(override val message: String) : RuntimeException()

class UniqueBeaconTimestampException(timestamp: String, device: String?, provide: String?) :
    PointsRepositoryException(message = "Entry at $timestamp ${if (device == null && provide == null) "" else "from $provide@$device "}already exists.")

