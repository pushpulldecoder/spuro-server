package sh.recompile.spuro.extensions.postgis


import net.postgis.jdbc.PGbox2d
import org.jetbrains.exposed.v1.core.Expression
import org.jetbrains.exposed.v1.core.ExpressionWithColumnType
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.QueryBuilder


data class STEnvelope(val box: PGbox2d, val boxSrid: Int = 4326, val columnSrid: Int = 4326)

infix fun ExpressionWithColumnType<*>.within(stEnvelope: STEnvelope): Op<Boolean> = InEnvelopeQuery(expr1 = this, stEnvelope = stEnvelope)
private class InEnvelopeQuery(val expr1: Expression<*>, val stEnvelope: STEnvelope) : Op<Boolean>() {
    override fun toQueryBuilder(queryBuilder: QueryBuilder) {
        with(receiver = queryBuilder) {
            val envelope = "ST_MakeEnvelope(${stEnvelope.box.llb.x}, ${stEnvelope.box.llb.y}, ${stEnvelope.box.urt.x}, ${stEnvelope.box.urt.y}, $stEnvelope.boxSrid)"

            val transformedEnvelope = if (stEnvelope.boxSrid != stEnvelope.columnSrid) "ST_Transform($envelope, ${stEnvelope.columnSrid})"
            else envelope

            +expr1
            +" && "
            +transformedEnvelope
        }
    }
}
