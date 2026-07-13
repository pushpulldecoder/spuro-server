package sh.recompile.spuro.authenticator

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.apikey.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.manager.ApiKeysManager
import sh.recompile.spuro.manager.UsersManager
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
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
                val user = usersManager.validateAndGetUser(email = credentials.name, password = credentials.password)
                if (user == null) {
                    logger.warn("{auth} Credentials validation failed", AUTH_BASIC)
                    UserPrincipal.Unauthorized
                } else {
                    logger.info("{auth} Valid user", AUTH_BASIC)
                    UserPrincipal.Authorized.BasicAuth(userId = user.id, email = user.email)
                }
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
//                    !!!   Validate issuer and other info
                val email = credentials.payload.getClaim("email").asString()
                if (email == "") {
                    logger.warn("{auth} Token validation failed", AUTH_JWT)
                    UserPrincipal.Unauthorized
                } else {
                    val user = usersManager.getUser(email = email)
                    if (user == null) {
                        logger.warn("{auth} Token validation failed", AUTH_JWT)
                        UserPrincipal.Unauthorized
                    } else {
                        logger.info("{auth} Valid user", AUTH_JWT)
                        UserPrincipal.Authorized.JwtAuth(userId = user.id, email = user.email)
                    }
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
                val apiKeyModel = apiKeysManager.validateApiKey(apiKey = apiKeyString)
                if (apiKeyModel == null) {
                    logger.warn("{auth} Api validation failed", AUTH_API_KEY)
                    UserPrincipal.Unauthorized
                } else {
                    try {
                        val userEntity = apiKeysManager.getUser(apiKeyModel = apiKeyModel)
                            ?: return@validate UserPrincipal.Unauthorized
                        logger.info("{auth} Valid user", AUTH_API_KEY)
//                        val permissions = apiKeyView.permissions.mapNotNull { ResourcePermissionIdMap[it] }
                        UserPrincipal.Authorized.ApiKeyAuth(
                            userId = userEntity.id,
                            email = userEntity.email,
                            permissions = apiKeyModel.permissions
                        )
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



