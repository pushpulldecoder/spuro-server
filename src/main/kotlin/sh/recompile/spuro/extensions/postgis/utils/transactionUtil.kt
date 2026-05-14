package sh.recompile.spuro.extensions.postgis.utils

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


fun <T> dbTransactionBlocking(
    readOnly: Boolean = false,
    db: Database? = null,
    statement: JdbcTransaction.() -> T
) = transaction(db = db, statement = statement)

