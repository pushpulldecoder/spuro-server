package sh.recompile.spuro.repository.apiKeyRepository

import sh.recompile.spuro.database.model.ApiKeyEntity
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.postgis.utils.dbTransactionBlocking
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IApiKeyRepository {

    /**
     * Puts a new [ApiKeyEntity]
     * @return Newly stored [ApiKeyEntity]
     * @throws ApiKeyRepositoryException
     * @throws ApiKeyNameConflictException
     * @throws ApiKeyValueConflictException
     * @throws ApiKeyUnknownPermissionException
     * @throws ApiKeyInvalidNameException
     */
    fun putApiKey(userId: Uuid, keyName: String, keyValue: String, permissions: List<Int>): ApiKeyEntity

    /**
     * Get [ApiKeyEntity] from [ApiKeyEntity.keyValue]
     * @throws ApiKeyRepositoryException
     */
    fun getApiKey(apiKeyValue: String): ApiKeyEntity?

    /**
     * Deletes [ApiKeyEntity] with [keyName]
     * @throws ApiKeyNotFoundException
     * @throws ApiKeyRepositoryException
     */
    fun deleteApiKey(userId: Uuid, keyName: String): Boolean

//    *** Kinda an antipattern but not exactly. Find a better way to perform it if possible.
    /**
     * Extract [ApiKeyEntity.user]. Workaround to access [dbTransactionBlocking] context.
     * @throws ApiKeyRepositoryException
     */
    fun getUser(apiKeyEntity: ApiKeyEntity): UserEntity
}
