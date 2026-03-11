package sh.recompile.spuro.extensions.postgis

import net.postgis.jdbc.PGgeometry
import org.apache.http.impl.auth.UnsupportedDigestAlgorithmException
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.statements.InsertStatement
import org.jetbrains.exposed.v1.core.vendors.H2Dialect
import org.jetbrains.exposed.v1.core.vendors.PostgreSQLDialect
import org.jetbrains.exposed.v1.core.vendors.currentDialect
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.io.WKTReader
import org.locationtech.jts.io.WKTWriter


fun Table.pointData(name: String, srid: Int = 4326) = registerColumn(name = name, PointDataColumnType(srid = srid))


@JvmName("setPointForNumber")
fun InsertStatement<Number>.setPoint(column: Column<PointData>, value: PointData) {
    this[column] = CustomFunction(
        functionName = "ST_GeomFromText",
        columnType = PointDataColumnType(srid = value.srid),
        stringLiteral(value.toWKT()), intLiteral(value = value.srid)
    )
}


@JvmName("setPointForEntityID")
fun InsertStatement<EntityID<Long>>.setPoint(column: Column<PointData>, value: PointData) {
    this[column] = CustomFunction(
        functionName = "ST_GeomFromText",
        columnType = PointDataColumnType(srid = value.srid),
        stringLiteral(value.toWKT()), intLiteral(value = value.srid)
    )
}

class PointDataColumnType(val srid: Int = 4326) : ColumnType<PointData>() {
    private val geometryFactory = GeometryFactory()
    private val wktReader = WKTReader(geometryFactory)
    private val wktWriter = WKTWriter()

    override fun sqlType(): String = "GEOMETRY(Point, $srid)"

    override fun valueFromDB(value: Any): PointData? {
        return when (value) {
            is PointData -> value
            is org.locationtech.jts.geom.Point -> PointData(value.x, value.y, value.srid)
            is net.postgis.jdbc.geometry.Point -> PointData(value.x, value.y, value.srid)
            is net.postgis.jdbc.PGgeometry -> {
                val geometry = value.geometry
                if (geometry is net.postgis.jdbc.geometry.Point) PointData(geometry.x, geometry.y, geometry.srid)
                else throw UnsupportedDigestAlgorithmException("${currentDialect.name}")
            }

            else -> throw UnsupportedDigestAlgorithmException("${currentDialect.name}")
        }
    }

    override fun notNullValueToDB(value: PointData): Any = when (currentDialect) {
        is PostgreSQLDialect -> {
            val point = net.postgis.jdbc.geometry.Point(value.x, value.y)
            point.srid = value.srid
            PGgeometry(point)
        }

        is H2Dialect -> {
            val coordinate = Coordinate(value.x, value.y)
            val point = geometryFactory.createPoint(coordinate)
            point.srid = value.srid
            point
        }

        else -> throw UnsupportedOperationException("Please use expression: it[point] = stGeomFromText(PointData(31.48784564, 10.52468574, 4326))")
    }
}

