package sh.recompile.spuro.extensions

import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter


fun OffsetDateTime.toPrettyString(): String {
    return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(this)
}
