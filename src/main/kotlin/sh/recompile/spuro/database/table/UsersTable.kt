package sh.recompile.spuro.database.table

import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.UuidEntity
import org.jetbrains.exposed.v1.dao.UuidEntityClass
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


object UsersTable : UuidTable(
    name = "spuro_users", columnName = "id"
) {
    val username: Column<String> = varchar(name = "username", length = 1024).uniqueIndex()
    val email: Column<String> = varchar(name = "email", length = 1024).uniqueIndex()
    val passwordHash: Column<String> = varchar(name = "password_hash", length = 2048)

    @OptIn(ExperimentalUuidApi::class)
    val avatarId: Column<Uuid?> = uuid(name = "avatar_id").nullable()
}

@OptIn(ExperimentalUuidApi::class)
class UserEntity(id: EntityID<Uuid>) : UuidEntity(id) {
    companion object : UuidEntityClass<UserEntity>(UsersTable)

    var username by UsersTable.username
    var email by UsersTable.email
    var passwordHash by UsersTable.passwordHash
    var avatarId by UsersTable.avatarId
}
