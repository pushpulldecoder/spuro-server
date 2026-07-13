package sh.recompile.spuro.repository.apiKeyRepository

import sh.recompile.spuro.database.model.ApiKeyModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
interface IApiKeysRepository {

    /**
     * Puts a new [ApiKeyModel]
     * @return Newly stored [ApiKeyModel]
     * @throws ApiKeyRepositoryException
     * @throws ApiKeyNameConflictException
     * @throws ApiKeyValueConflictException
     * @throws ApiKeyUnknownPermissionException
     * @throws ApiKeyInvalidNameException
     */
    fun putApiKey(userId: Uuid, keyName: String, keyValue: String, permissions: List<Int>): ApiKeyModel

    /**
     * Get [ApiKeyModel] from [ApiKeyModel.keyValue]
     * @throws ApiKeyRepositoryException
     */
    fun getApiKey(apiKeyValue: String): ApiKeyModel?

    /**
     * Deletes [ApiKeyModel] with [keyName]
     * @throws ApiKeyNotFoundException
     * @throws ApiKeyRepositoryException
     */
    fun deleteApiKey(userId: Uuid, keyName: String): Boolean
}
