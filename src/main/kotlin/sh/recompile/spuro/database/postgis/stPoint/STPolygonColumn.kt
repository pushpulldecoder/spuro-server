package sh.recompile.spuro.database.postgis.stPoint

import net.postgis.jdbc.PGgeometry
import net.postgis.jdbc.geometry.Polygon
import org.jetbrains.exposed.v1.core.ColumnType
import org.jetbrains.exposed.v1.core.Table


fun Table.polygon(name: String) = registerColumn(name = name, type = STPolygonColumn())

class STPolygonColumn : ColumnType<Polygon>() {
    override fun sqlType(): String = "geometry(polygon, 4326)"

    override fun valueFromDB(value: Any): Polygon {
        return when (value) {
            is Polygon -> value
            is PGgeometry -> Polygon(value.value)
            else -> throw IllegalArgumentException("Unexpected value of type Polygon: $value")
        }
    }

    override fun notNullValueToDB(value: Polygon): Any {
        return PGgeometry(value)
    }
}
