package sh.recompile.spuro.manager

import io.klogging.noCoLogger
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.database.model.ApiKeyEntity
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.Alice
import sh.recompile.spuro.repository.apiKeyRepository.*
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class ApiKeysManager : KoinComponent {
    private val logger = noCoLogger<ApiKeysManager>()

    val apiKeysRepository: IApiKeysRepository by inject()

    /**
     * @throws ApiKeyNameConflictException Api [keyName] already exists
     * @throws ApiKeyUnknownPermissionException [permissions] list is either empty of cannot map some entries
     * @throws ApiKeyInvalidNameException [keyName] contains invalid characters
     * @throws ApiKeyRepositoryException Unhandled exception or value conflict after 5 retries
     */
    fun generateNewApiKey(userId: Uuid, keyName: String, permissions: List<Int>): String {
        var trialCount = 0
        while (trialCount < 5) {
            val newKeyValue = Alice.generateRandomHex(size = 32)
            try {
                val keyId = apiKeysRepository.putApiKey(userId = userId, keyName = keyName, keyValue = newKeyValue, permissions = permissions)
                return newKeyValue
            } catch (e: ApiKeyNameConflictException) {
                logger.debug(e) { "Api key name already exists" }
                throw e
            } catch (e: ApiKeyValueConflictException) {
                logger.error(e) { "Api key value already exists" }
//                another retry
            } catch (e: ApiKeyInvalidNameException) {
                logger.debug(e) { "Api key invalid name $keyName" }
                throw e
            } catch (e: ApiKeyUnknownPermissionException) {
                logger.debug(e) { "Api key unknown permission $keyName : $permissions" }
                throw e
            } catch (e: ApiKeyRepositoryException) {
                logger.debug(e) { "Unknown error generating new api key" }
                throw e
            }
            trialCount++
        }

        throw ApiKeyRepositoryException("Unable to generate api key for $keyName")
    }

    fun deleteApiKey(userId: Uuid, keyName: String): Boolean {
        return apiKeysRepository.deleteApiKey(userId = userId, keyName = keyName)
    }

    fun getUser(apiKeyEntity: ApiKeyEntity): UserEntity {
        return apiKeysRepository.getUser(apiKeyEntity = apiKeyEntity)
    }

    fun validateApiKey(apiKey: String): ApiKeyEntity? {
        val apiKeyEntity = apiKeysRepository.getApiKey(apiKey)
        return apiKeyEntity
    }
}