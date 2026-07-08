package sh.recompile.spuro.database.postgis.stLineString

import net.postgis.jdbc.PGgeometry
import net.postgis.jdbc.geometry.LineString
import org.jetbrains.exposed.v1.core.ColumnType
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.vendors.H2Dialect
import org.jetbrains.exposed.v1.core.vendors.PostgreSQLDialect
import org.jetbrains.exposed.v1.core.vendors.currentDialect


fun Table.lineString(name: String) = registerColumn(name = name, type = STLineStringColumn())

class STLineStringColumn : ColumnType<LineString>() {

    override fun sqlType(): String = "STLineString"

    override fun valueFromDB(value: Any): LineString {
        return when (value) {
            is String -> LineString(value)
            else -> LineString(value.toString())
        }
    }

    override fun notNullValueToDB(value: LineString): Any = when (currentDialect) {
        is PostgreSQLDialect -> PGgeometry(value)

        is H2Dialect -> TODO()

        else -> throw UnsupportedOperationException("Please use expression: it[point] = stGeomFromText(PointData(31.48784564, 10.52468574, 4326))")
    }
}
