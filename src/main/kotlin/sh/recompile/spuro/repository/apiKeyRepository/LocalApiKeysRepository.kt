package sh.recompile.spuro.repository.apiKeyRepository

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.postgresql.util.PSQLException
import sh.recompile.spuro.api.v1.ResourcePermissionIdMap
import sh.recompile.spuro.database.model.ApiKeyEntity
import sh.recompile.spuro.database.model.ApiKeysTable
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.database.utils.dbTransactionBlocking
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class LocalApiKeysRepository(private val database: Database) : IApiKeysRepository {
    private val logger = noCoLogger<LocalApiKeysRepository>()

    override fun putApiKey(userId: Uuid, keyName: String, keyValue: String, permissions: List<Int>): ApiKeyEntity {
        if (!isApiKeyNameValid(keyName = keyName)) throw ApiKeyInvalidNameException()
        val mappedPermissions = permissions.map { ResourcePermissionIdMap[it] }
        if (mappedPermissions.isEmpty()) throw ApiKeyUnknownPermissionException()
        if (mappedPermissions.contains(null)) throw ApiKeyUnknownPermissionException()

        val user = dbTransactionBlocking(db = database) { UserEntity.findById(userId) }
        if (user == null) throw ApiKeyRepositoryException(message = "Unknown error")

        try {
            return dbTransactionBlocking(db = database) {
                ApiKeyEntity.new {
                    this.user = user
                    this.keyName = keyName
                    this.keyValue = keyValue
                    this.permissions = permissions
                }
            }
        } catch (e: ExposedSQLException) {
            logger.error(e) { "Failed to insert $keyName" }
            val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
            when (constraint) {
                "spuro_api_keys__unique__key_name" -> throw ApiKeyNameConflictException()
                "spuro_api_keys__unique__key_value" -> throw ApiKeyValueConflictException()
                "spuro_api_keys__fk__user_id" -> throw ApiKeyRepositoryException(message = "Unknown error")
                else -> throw ApiKeyRepositoryException(message = "Failed to insert $keyName")
            }
        } catch (e: Exception) {
            logger.error(e) { "Failed to insert $keyName $keyValue" }
            throw ApiKeyRepositoryException(message = "Failed to insert $keyName")
        }
    }

    override fun getApiKey(apiKeyValue: String): ApiKeyEntity? {
        return try {
            dbTransactionBlocking(readOnly = true) {
                ApiKeyEntity.find { ApiKeysTable.keyValue eq apiKeyValue }.firstOrNull()
            }
        } catch (e: ExposedSQLException) {
            logger.error(e)
            throw ApiKeyRepositoryException(message = "Failed to get api key $apiKeyValue")
        } catch (e: Exception) {
            logger.error(e) { "Failed to get api key $apiKeyValue" }
            throw ApiKeyRepositoryException(message = "Failed to get api key $apiKeyValue")
        }
    }

    override fun deleteApiKey(userId: Uuid, keyName: String): Boolean {
        return try {
            dbTransactionBlocking(db = database) {

                val apiKeyEntity = ApiKeyEntity.find { (ApiKeysTable.userId eq userId) and (ApiKeysTable.keyName eq keyName) }.firstOrNull()
                if (apiKeyEntity == null) throw ApiKeyNotFoundException(message = "Cannot delete api key. Not found.")
                apiKeyEntity.delete()
                true
            }
        } catch (e: ApiKeyNotFoundException) {
            logger.error(e) { e.message }
            throw e
        } catch (e: Exception) {
            logger.error(e) { "Failed to delete $keyName" }
            throw ApiKeyRepositoryException(message = "Failed to delete $keyName. Unknown error.")
        }
    }

    override fun getUser(apiKeyEntity: ApiKeyEntity): UserEntity {
        return try {
            dbTransactionBlocking(db = database) {
                apiKeyEntity.user
            }
        } catch (e: Exception) {
            logger.error(e)
            throw ApiKeyRepositoryException(message = "Failed to get user from key")
        }
    }

    /**
     * [ApiKeyEntity.keyName] must only contain alphanumeric characters or dash(-)
     */
    private fun isApiKeyNameValid(keyName: String): Boolean {
        val validChars = ('a'..'z').toSet() + ('A'..'Z').toSet() + ('0'..'9').toSet() + setOf('-')
        for (char in keyName) {
            if (char !in validChars) return false
        }
        return true
    }
}
