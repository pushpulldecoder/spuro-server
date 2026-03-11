package sh.recompile.spuro.extensions.postgis

import org.jetbrains.exposed.v1.core.CustomStringFunction
import org.jetbrains.exposed.v1.core.Expression
import org.jetbrains.exposed.v1.core.stringLiteral


fun dateTimeToDateChar2(param: Expression<*>) = CustomStringFunction(
    functionName = "TO_CHAR",
    param,
    stringLiteral("YYYY-MM-DD")
)

