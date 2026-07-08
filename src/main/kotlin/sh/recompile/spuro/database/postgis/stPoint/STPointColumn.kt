package sh.recompile.spuro.database.postgis.stPoint

import net.postgis.jdbc.PGgeometry
import net.postgis.jdbc.geometry.Point
import org.apache.http.impl.auth.UnsupportedDigestAlgorithmException
import org.jetbrains.exposed.v1.core.ColumnType
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.vendors.H2Dialect
import org.jetbrains.exposed.v1.core.vendors.PostgreSQLDialect
import org.jetbrains.exposed.v1.core.vendors.currentDialect
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.io.WKTReader
import org.locationtech.jts.io.WKTWriter


fun Table.stPoint(
    name: String,
    srid: Int = 4326
) = registerColumn(
    name = name,
    type = STPointColumn(srid = srid)
)

class STPointColumn(val srid: Int = 4326) : ColumnType<Point>() {
    private val geometryFactory = GeometryFactory()
    private val wktReader = WKTReader(geometryFactory)
    private val wktWriter = WKTWriter()

    override fun sqlType(): String = "geometry(point, $srid)"

    override fun valueFromDB(value: Any): Point {
        return when (value) {
            is Point -> value
            is PGgeometry -> {
                val geometry = value.geometry
                geometry as? Point ?: throw UnsupportedDigestAlgorithmException(currentDialect.name)
            }

            else -> throw UnsupportedDigestAlgorithmException(currentDialect.name)
        }
    }

    override fun notNullValueToDB(value: Point): Any = when (currentDialect) {
        is PostgreSQLDialect -> PGgeometry(value)

        is H2Dialect -> {
            val coordinate = Coordinate(value.x, value.y)
            val point = geometryFactory.createPoint(coordinate)
            point.srid = value.srid
            point
        }

        else -> throw UnsupportedOperationException("Please use expression: it[point] = stGeomFromText(PointData(31.48784564, 10.52468574, 4326))")
    }
}

//@JvmName("setPointForNumber")
//fun InsertStatement<Number>.setPoint(column: Column<STPoint>, value: STPoint) {
//    this[column] = CustomFunction(
//        functionName = "ST_GeomFromText",
//        columnType = STPointColumn(srid = value.srid),
//        stringLiteral(value.toWKT()), intLiteral(value = value.srid)
//    )
//}
//
//@JvmName("setPointForEntityID")
//fun InsertStatement<EntityID<Long>>.setPoint(column: Column<STPoint>, value: STPoint) {
//    this[column] = CustomFunction(
//        functionName = "ST_GeomFromText",
//        columnType = STPointColumn(srid = value.srid),
//        stringLiteral(value.toWKT()), intLiteral(value = value.srid)
//    )
//}
