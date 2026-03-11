package sh.recompile.spuro.authenticator

import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.apikey.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.manager.ApiKeyManager
import sh.recompile.spuro.manager.UserManager
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
class SpuroAuthenticator() : KoinComponent {
    private val logger = noCoLogger<SpuroAuthenticator>()

    val appConfig: AppConfig by inject()

    val userManager: UserManager by inject()
    val apiKeyManager: ApiKeyManager by inject()

    fun basicValidator(authenticationConfig: AuthenticationConfig) {
        authenticationConfig.basic(name = AUTH_BASIC) {
            realm = "/"
            validate { credentials ->
                val user = userManager.validateAndGetUser(email = credentials.name, password = credentials.password)
                if (user == null) {
                    logger.warn("{auth} Credentials validation failed", AUTH_BASIC)
                    UserPrincipal1.Unauthorized
                } else {
                    logger.info("{auth} Valid user", AUTH_BASIC)
                    UserPrincipal1.Authorized.BasicAuth(userId = user.id.value, email = user.email)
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
                    UserPrincipal1.Unauthorized
                } else {
                    val user = userManager.getUser(email = email)
                    if (user == null) {
                        logger.warn("{auth} Token validation failed", AUTH_JWT)
                        UserPrincipal1.Unauthorized
                    } else {
                        logger.info("{auth} Valid user", AUTH_JWT)
                        UserPrincipal1.Authorized.JwtAuth(userId = user.id.value, email = user.email)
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
                val apiKeyEntity = apiKeyManager.validateApiKey(apiKey = apiKeyString)
                if (apiKeyEntity == null) {
                    logger.warn("{auth} Api validation failed", AUTH_API_KEY)
                    UserPrincipal1.Unauthorized
                } else {
                    try {
                        val userEntity = apiKeyManager.getUser(apiKeyEntity = apiKeyEntity)
                        logger.info("{auth} Valid user", AUTH_API_KEY)
//                        val permissions = apiKeyView.permissions.mapNotNull { ResourcePermissionIdMap[it] }
                        UserPrincipal1.Authorized.ApiKeyAuth(userId = userEntity.id.value, email = userEntity.email, permissions = apiKeyEntity.permissions)
                    } catch (e: Exception) {
                        logger.error(e)
                        logger.warn("{auth} Api validation failed", AUTH_API_KEY)
                        UserPrincipal1.Unauthorized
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



