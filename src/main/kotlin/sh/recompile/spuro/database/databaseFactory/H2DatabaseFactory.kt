package sh.recompile.spuro.database.databaseFactory

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import sh.recompile.spuro.database.table.ApiKeysTable
import sh.recompile.spuro.database.table.PointsStagingTable
import sh.recompile.spuro.database.table.PointsTable
import sh.recompile.spuro.database.table.UsersTable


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
