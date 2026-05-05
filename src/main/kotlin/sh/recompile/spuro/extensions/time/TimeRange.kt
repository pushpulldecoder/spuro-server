package sh.recompile.spuro.extensions.time

import java.time.OffsetDateTime


data class TimeRange(val startTimestamp: OffsetDateTime, val endTimestamp: OffsetDateTime) {
    companion object {
        fun last24Hours() = OffsetDateTime.now().let { now -> TimeRange(now.minusDays(1L), now) }
    }
}
