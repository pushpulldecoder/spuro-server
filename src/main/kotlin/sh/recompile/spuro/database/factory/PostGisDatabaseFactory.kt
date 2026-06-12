package sh.recompile.spuro.database.factory

import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database

class PostGisDatabaseFactory : DatabaseFactory() {
    override fun buildDatabase(dbConfig: DbConfig): Database {

        val dataSource = this.buildDataSource(dbConfig)
        val database = Database.connect(dataSource)

        return database
    }

    override fun migrate(dbConfig: DbConfig) {
        Flyway.configure()
            .dataSource(dbConfig.jdbcUrl, dbConfig.username, dbConfig.password)
            .baselineOnMigrate(true)
            .validateMigrationNaming(true)
            .loggers("auto")
            .load()
            .migrate()
    }

    companion object {
        const val TAG = "PostGisDatabaseFactory"
    }
}