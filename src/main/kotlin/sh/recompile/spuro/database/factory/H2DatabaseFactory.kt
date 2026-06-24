package sh.recompile.spuro.database.factory

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import sh.recompile.spuro.database.model.ApiKeysTable
import sh.recompile.spuro.database.model.PointsStagingTable
import sh.recompile.spuro.database.model.UsersTable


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
            PointsStagingTable,
        )
    }
}
