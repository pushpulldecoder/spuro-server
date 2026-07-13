package sh.recompile.spuro.database.model

import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.UuidEntity
import org.jetbrains.exposed.v1.dao.UuidEntityClass
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

object ApiKeysTable : UuidTable(
    name = "spuro_api_keys",
    columnName = "id"
) {
    @OptIn(ExperimentalUuidApi::class)
//    val userId = uuid(name = "user_id").references(ref = UserTable.id, onDelete = ReferenceOption.CASCADE)
    val userId = reference(name = "user_id", foreign = UsersTable, onDelete = ReferenceOption.CASCADE, fkName = "id")
    val keyName = varchar(name = "key_name", length = 1024).uniqueIndex()
    val keyValue: Column<String> = varchar(name = "key_value", length = 1024).uniqueIndex()
    val permissions: Column<List<Int>> = array<Int>(name = "permissions")
}

@OptIn(ExperimentalUuidApi::class)
class ApiKeyEntity(id: EntityID<Uuid>) : UuidEntity(id) {
    companion object : UuidEntityClass<ApiKeyEntity>(ApiKeysTable)

    var user by UserEntity referencedOn ApiKeysTable.userId
    var keyName by ApiKeysTable.keyName
    var keyValue by ApiKeysTable.keyValue
    var permissions by ApiKeysTable.permissions
}

data class ApiKeyModel(
    val id: Uuid,
    val userId: Uuid,
    val keyName: String,
    val keyValue: String,
    val permissions: List<Int>,
) {
    companion object {

        context(jdbcTransaction: JdbcTransaction)
        fun fromEntity(entity: ApiKeyEntity): ApiKeyModel {
            return with(jdbcTransaction) {
                ApiKeyModel(
                    id = entity.id.value,
                    userId = entity.user.id.value,
                    keyName = entity.keyName,
                    keyValue = entity.keyValue,
                    permissions = entity.permissions,
                )
            }
        }
    }
}
