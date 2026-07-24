package sh.recompile.spuro.api.v1.resource.users

import arrow.core.raise.fold
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.ResourcePermission
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.manager.ApiKeysManager
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.apiKeyRepository.*
import sh.recompile.spuro.repository.fileRepository.FileFormatError
import sh.recompile.spuro.repository.fileRepository.FileIOError
import sh.recompile.spuro.repository.usersRepository.UserNotFoundError


@Inject
class UserResource(
    private val appConfig: AppConfig,
    private val usersManager: UsersManager,
    private val apiKeysManager: ApiKeysManager
) : ApiV1() {
    private val logger = noCoLogger<UserResource>()

    fun ping(): ApiResponse<String> {
        return ApiResponse.Ok(status = HttpStatusCode.OK, data = "pong")
    }

    context(userPrincipal: UserPrincipal.Authorized)
    fun getProfile4User(): ApiResponse<UserResponse.Profile> {
        val userEntityEither = usersManager.getUser(userPrincipal.userId)
        return userEntityEither.fold(
            ifLeft = { error: SError ->
                when (error) {
                    is UserNotFoundError -> ApiResponse.Error(status = HttpStatusCode.NotFound, errorMessage = "User not found")
                    is SError -> ApiResponse.Error(status = HttpStatusCode.InternalServerError, errorMessage = "Unknown error")
                }
            },
            ifRight = { userEntity ->
                val profile = UserResponse.Profile(
                    username = userEntity.username,
                    email = userEntity.email,
                    avatarId = userEntity.avatarId
                )

                ApiResponse.Ok(status = HttpStatusCode.OK, data = profile)
            }
        )
    }

    context(userPrincipal: UserPrincipal.Authorized)
    fun updateAvatar4User(data: ByteArray): ApiResponse<Unit> = fold(
        block = { usersManager.updateUserAvatar(userPrincipal.userId, data) },
        recover = { error: SError ->
            when (error) {
                is FileFormatError -> ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Invalid file format. Use PNG or JPEG file")
                is FileIOError -> ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unknown Error")
                is SError -> ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unknown Error")
            }
        },
        transform = {
            ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
        }
    )

    context(userPrincipal: UserPrincipal.Authorized)
    fun createApiKey4User(keyPermissions: UserResponse.ApiKeyPermissions): ApiResponse<String> {
        try {
            val apiKey = apiKeysManager.generateNewApiKey(userId = userPrincipal.userId, keyName = keyPermissions.keyName, permissions = keyPermissions.permissions)
            return ApiResponse.Ok(status = HttpStatusCode.Created, data = apiKey)
        } catch (e: ApiKeyRepositoryException) {
            return when (e) {
                is ApiKeyNameConflictException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key already exists; Use a different name")
                is ApiKeyUnknownPermissionException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Cannot find provided permissions")
                is ApiKeyInvalidNameException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key name must only contain alphanumeric characters or dash -")
                else -> ApiResponse.Error(status = HttpStatusCode.InternalServerError, errorMessage = "Unable to create Api key. Try again later or contact admin")
            }
        }
    }

    context(userPrincipal: UserPrincipal.Authorized)
    fun deleteApiKey4User(keyName: String): ApiResponse<Unit> {
        try {
            val isDeleted = apiKeysManager.deleteApiKey(userId = userPrincipal.userId, keyName = keyName)
            return if (isDeleted) ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
            else ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key not found. Nothing to delete.")
        } catch (e: ApiKeyRepositoryException) {
            logger.error(e)
            return when (e) {
                is ApiKeyNotFoundException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key not found. Nothing to delete.")
                is ApiKeyRepositoryException -> ApiResponse.Error(status = HttpStatusCode.InternalServerError, errorMessage = "Unable to delete ApiKey")
            }
        }
    }

    context(route: Route)
    override fun buildRoute() {
        val logger = noCoLogger<UserResource>()

        with(route) {
            authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
                get<UserRoute.Ping> { path ->
                    this@UserResource.onAuthenticate(
                        checkAccessCondition = { userPrincipal -> ResourcePermission.UserRoute.PingGet.id in userPrincipal.permissions }
                    ) {
                        val response = this@UserResource.ping()
                        call.respond(apiResponse = response)
                    }
                }

                get<UserRoute.Profile> {
                    this@UserResource.onAuthenticate(
                        checkAccessCondition = { userPrincipal -> ResourcePermission.UserRoute.ProfileGet.id in userPrincipal.permissions }
                    ) {
                        val response = this@UserResource.getProfile4User()
                        call.respond(apiResponse = response)
                    }
                }

                post<UserRoute.Avatar, ByteArray> { _, data ->
                    this@UserResource.onAuthenticate(
                        checkAccessCondition = { userPrincipal -> ResourcePermission.UserRoute.AvatarPost.id in userPrincipal.permissions }
                    ) {
                        val response = this@UserResource.updateAvatar4User(data = data)
                        call.respond(apiResponse = response)
                    }
                }
            }

            post<UserRoute.ApiKey, UserResponse.ApiKeyPermissions> { _, keyPermissions ->
                this@UserResource.onAuthenticate(
                    checkAccessCondition = { true }
                ) {
                    val response = this@UserResource.createApiKey4User(keyPermissions = keyPermissions)
                    call.respond(apiResponse = response)
                }
            }

            delete<UserRoute.ApiKey.ApiKeyId> { apiKeyId ->
                this@UserResource.onAuthenticate(
                    checkAccessCondition = { true }
                ) {
                    val response = this@UserResource.deleteApiKey4User(keyName = apiKeyId.name)
                    call.respond(apiResponse = response)
                }
            }
        }
    }
}

