package sh.recompile.spuro.database.factory

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import sh.recompile.spuro.model.dbModel.ApiKeysTable
import sh.recompile.spuro.model.dbModel.PointsStagingTable
import sh.recompile.spuro.model.dbModel.PointsTable
import sh.recompile.spuro.model.dbModel.UsersTable


class H2DatabaseFactory : DatabaseFactory() {
    override fun buildDatabase(dbConfig: DbConfig): Database {
//        !!! TODO
        val db = Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver")
        return db
    }

    override fun migrate(dbConfig: DbConfig) {
        SchemaUtils.create(
            UsersTable,
            ApiKeysTable,
            PointsTable,
            PointsStagingTable
        )
    }
}
