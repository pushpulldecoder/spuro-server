package sh.recompile.spuro.api.v1.user

import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal1
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.database.model.ResourcePermission
import sh.recompile.spuro.manager.ApiKeyManager
import sh.recompile.spuro.manager.UserManager
import sh.recompile.spuro.repository.apiKeyRepository.ApiKeyInvalidNameException
import sh.recompile.spuro.repository.apiKeyRepository.ApiKeyNameConflictException
import sh.recompile.spuro.repository.apiKeyRepository.ApiKeyNotFoundException
import sh.recompile.spuro.repository.apiKeyRepository.ApiKeyRepositoryException
import sh.recompile.spuro.repository.apiKeyRepository.ApiKeyUnknownPermissionException
import sh.recompile.spuro.repository.fileRepository.UnknownFileTypeException
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class UserResource : ApiV1(), KoinComponent {
    private val logger = noCoLogger<UserResource>()
    val appConfig: AppConfig by inject()

    val userManager: UserManager by inject()
    val apiKeyManager: ApiKeyManager by inject()

    fun ping(): ApiResponse<String> {
        return ApiResponse.Ok(status = HttpStatusCode.OK, data = "pong")
    }

    fun getProfile(userPrincipal: UserPrincipal1.Authorized): ApiResponse<UserResponse.Profile> {
        val userView = userManager.getUser(id = userPrincipal.userId)
        return if (userView == null) ApiResponse.Error(status = HttpStatusCode.NotFound, errorMessage = "User not found")
        else {
            val profile = UserResponse.Profile(
                username = userView.username,
                email = userView.email,
                avatarId = userView.avatarId
            )

            ApiResponse.Ok(status = HttpStatusCode.OK, data = profile)
        }
    }

    fun updateAvatar(userPrincipal: UserPrincipal1.Authorized, data: ByteArray): ApiResponse<Unit> {
        try {
            val userView = userManager.updateUserAvatar(userPrincipal.userId, data)
            return ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
        } catch (e: Exception) {
            return when(e) {
                is  UnknownFileTypeException -> ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = e.message)
                else -> ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unable to upload avatar" ?: "Unknown Error")
            }
        }
    }

    fun createApiKey(userPrincipal: UserPrincipal1.Authorized, keyPermissions: UserResponse.ApiKeyPermissions): ApiResponse<String> {
        try {
            val apiKey = apiKeyManager.generateNewApiKey(userId = userPrincipal.userId, keyName = keyPermissions.keyName, permissions = keyPermissions.permissions)
            return ApiResponse.Ok(status = HttpStatusCode.Created, data = apiKey)
        } catch (e: ApiKeyRepositoryException) {
           return when(e) {
                is ApiKeyNameConflictException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key already exists; Use a different name")
                is ApiKeyUnknownPermissionException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Cannot find provided permissions")
                is ApiKeyInvalidNameException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key name must only contain alphanumeric characters or dash -")
                else -> ApiResponse.Error(status = HttpStatusCode.InternalServerError, errorMessage = "Unable to create Api key. Try again later or contact admin")
            }
        }
    }

    fun deleteApiKey(userPrincipal: UserPrincipal1.Authorized, keyName: String): ApiResponse<Unit> {
        try {
            val isDeleted = apiKeyManager.deleteApiKey(userId = userPrincipal.userId, keyName = keyName)
            return if (isDeleted) ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
            else ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key not found. Nothing to delete.")
        } catch (e: ApiKeyRepositoryException) {
            logger.error(e)
            return when(e) {
                is ApiKeyNotFoundException -> ApiResponse.Error(status = HttpStatusCode.BadRequest, errorMessage = "Api key not found. Nothing to delete.")
                is ApiKeyRepositoryException -> ApiResponse.Error(status = HttpStatusCode.InternalServerError, errorMessage = "Unable to delete ApiKey")
            }
        }
    }
}

fun Route.userResource() {
    val userResource: UserResource by inject()
    val logger = noCoLogger<UserResource>()

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        get<UserRoute.Ping> { path ->
            userResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.UserRoute.PingGet.id in userPrincipal.permissions }
            ) { _ ->
                val response = userResource.ping()
                call.respond(apiResponse = response)
            }
        }

        get<UserRoute.Profile> {
            userResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.UserRoute.ProfileGet.id in userPrincipal.permissions }
            ) { userPrincipal ->
                val response = userResource.getProfile(userPrincipal = userPrincipal)
                call.respond(apiResponse = response)
            }
        }

        post<UserRoute.Avatar, ByteArray> { _, data ->
            userResource.onAuthenticate(
                routingContext = this,
                checkAccessCondition = { userPrincipal -> ResourcePermission.UserRoute.AvatarPost.id in userPrincipal.permissions }
            ) { userPrincipal ->
                val response = userResource.updateAvatar(userPrincipal = userPrincipal, data = data)
                call.respond(apiResponse = response)
            }
        }
    }

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        post<UserRoute.ApiKey, UserResponse.ApiKeyPermissions> { _, keyPermissions ->
            userResource.onAuthenticate(routingContext = this) { userPrincipal ->
                val response = userResource.createApiKey(userPrincipal = userPrincipal, keyPermissions = keyPermissions)
                call.respond(apiResponse = response)
            }
        }

        delete<UserRoute.ApiKey.ApiKeyId> { apiKeyId ->
            userResource.onAuthenticate(routingContext = this) { userPrincipal ->
                val response = userResource.deleteApiKey(userPrincipal = userPrincipal, keyName = apiKeyId.name)
                call.respond(apiResponse = response)
            }
        }
    }
}
