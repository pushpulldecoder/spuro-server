package sh.recompile.spuro.database.databaseFactory

import com.zaxxer.hikari.HikariDataSource
import com.zaxxer.hikari.util.IsolationLevel
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


abstract class DatabaseFactory {
    open fun buildDataSource(dbConfig: DbConfig): HikariDataSource = HikariDataSource().apply {
        this.jdbcUrl = dbConfig.jdbcUrl
        this.username = dbConfig.username
        this.password = dbConfig.password
        this.isReadOnly = false
        this.driverClassName = "org.postgresql.Driver"

//        ???   What us transaction isolation
        this.transactionIsolation = IsolationLevel.TRANSACTION_SERIALIZABLE.name

//        ???   What is optimal pool size
        this.maximumPoolSize = 3
    }

    abstract fun buildDatabase(dbConfig: DbConfig): Database
    abstract fun migrate(dbConfig: DbConfig)

    companion object {
        fun <T> dbTransactionBlocking(
            readOnly: Boolean = false, db: Database? = null, statement: JdbcTransaction.() -> T
        ) = transaction(db = db, statement = statement, readOnly = readOnly)
    }
}