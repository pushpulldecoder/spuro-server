package sh.recompile.spuro.repository.apiKeyRepository


open class ApiKeyRepositoryException(override val message: String) : RuntimeException()
class ApiKeyNameConflictException(override val message: String = "Api key already exists. Try with another name") : ApiKeyRepositoryException(message)
class ApiKeyValueConflictException(override val message: String = "Api key already exists. Try with another name") : ApiKeyRepositoryException(message)
class ApiKeyNotFoundException(override val message: String) : ApiKeyRepositoryException(message)
class ApiKeyInvalidNameException(override val message: String = "Api key name must contain lowercase, uppercase alphabets, numbers or dash -") : ApiKeyRepositoryException(message)
class ApiKeyUnknownPermissionException(override val message: String = "Unable to generate api key with provided permission") : ApiKeyRepositoryException(message)