package sh.recompile.spuro.authenticator

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.apikey.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.manager.ApiKeysManager
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.usersRepository.InvalidUserCredentials
import sh.recompile.spuro.repository.usersRepository.UserNotFoundError


@Inject
class SpuroAuthenticator(
    val appConfig: AppConfig,
    val usersManager: UsersManager,
    val apiKeysManager: ApiKeysManager,
) {
    private val logger = noCoLogger<SpuroAuthenticator>()

    fun basicValidator(authenticationConfig: AuthenticationConfig) {
        authenticationConfig.basic(name = AUTH_BASIC) {
            realm = "/"
            validate { credentials ->
                usersManager
                    .validateAndGetUser(email = credentials.name, password = credentials.password)
                    .fold(
                        ifLeft = { error ->
                            when (error) {
                                is UserNotFoundError -> logger.warn("{auth} {error} Credentials validation failed", AUTH_BASIC, error)
                                is InvalidUserCredentials -> logger.warn("{auth} {error} Credentials validation failed", AUTH_BASIC, error)
                                is SError -> logger.warn("{auth} {error} Credentials validation failed", AUTH_BASIC, error)
                            }
                            UserPrincipal.Unauthorized
                        },
                        ifRight = { userEntity ->
                            logger.info("{auth} Valid user", AUTH_BASIC)
                            UserPrincipal.Authorized.BasicAuth(userId = userEntity.id.value, email = userEntity.email)
                        }
                    )
            }
        }
    }

    fun jwtValidator(authenticationConfig: AuthenticationConfig) {
        authenticationConfig.jwt(name = AUTH_JWT) {
            realm = appConfig.jwtRealm
            verifier(appConfig.jwkProvider, appConfig.jwtIssuer) {
                acceptLeeway(3)
            }

            validate { credentials ->
//              !!! TODO   Validate issuer and other info
                val email = credentials.payload.getClaim("email").asString()
                if (email == "") {
                    logger.warn("{auth} Token validation failed", AUTH_JWT)
                    UserPrincipal.Unauthorized
                } else {
                    usersManager
                        .getUser(email = email)
                        .fold(
                            ifLeft = { error ->
                                logger.warn("{auth} Token validation failed", AUTH_JWT)
                                UserPrincipal.Unauthorized
                            },
                            ifRight = { userEntity ->
                                logger.info("{auth} Valid user", AUTH_JWT)
                                UserPrincipal.Authorized.JwtAuth(userId = userEntity.id.value, email = userEntity.email)
                            }
                        )
                }
            }

            challenge { defaultScheme, realm ->
                logger.warn("{auth} Token validation failed", AUTH_JWT)
                call.respond(HttpStatusCode.Unauthorized, "Token is not valid or has expired")
            }
        }
    }

    fun apiKeyValidator(authenticationConfig: AuthenticationConfig) {
        authenticationConfig.apiKey(name = AUTH_API_KEY) {
            headerName = "super-secret-key"
            validate { apiKeyString ->
                val apiKeyEntity = apiKeysManager.validateApiKey(apiKey = apiKeyString)
                if (apiKeyEntity == null) {
                    logger.warn("{auth} Api validation failed", AUTH_API_KEY)
                    UserPrincipal.Unauthorized
                } else {
                    try {
                        val userEntity = apiKeysManager.getUser(apiKeyEntity = apiKeyEntity)
                        logger.info("{auth} Valid user", AUTH_API_KEY)
//                        val permissions = apiKeyView.permissions.mapNotNull { ResourcePermissionIdMap[it] }
                        UserPrincipal.Authorized.ApiKeyAuth(userId = userEntity.id.value, email = userEntity.email, permissions = apiKeyEntity.permissions)
                    } catch (e: Exception) {
                        logger.error(e)
                        logger.warn("{auth} Api validation failed", AUTH_API_KEY)
                        UserPrincipal.Unauthorized
                    }
                }
            }
        }
    }

    companion object {
        const val AUTH_BASIC = "auth-basic"
        const val AUTH_JWT = "auth-jwt"
        const val AUTH_API_KEY = "auth-api"
    }
}



