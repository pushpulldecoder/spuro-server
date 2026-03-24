package sh.recompile.spuro.extensions.time

import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import sh.recompile.spuro.extensions.result.Result


fun OffsetDateTime.toPrettyString(): String {
    return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(this)
}

fun timesToRange(start: String, end: String): Result<TimeRange, TimeError> {
    val startTimestamp = try {
         OffsetDateTime.parse(start)
    } catch (e: Exception)  {
        return Result.failure(TimeError.ParseError("Error parsing start timestamp"))
    }
    val endTimestamp = try {
        OffsetDateTime.parse(end)
    } catch (e: Exception)  {
        return Result.failure(TimeError.ParseError("Error parsing end timestamp"))
    }

    return Result.success(TimeRange(startTimestamp, endTimestamp))
}


