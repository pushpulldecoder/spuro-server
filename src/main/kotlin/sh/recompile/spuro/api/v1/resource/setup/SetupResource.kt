package sh.recompile.spuro.api.v1.resource.setup

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.userRepository.UserEmailAlreadyExistsException
import sh.recompile.spuro.repository.userRepository.UserNameAlreadyExistsException
import sh.recompile.spuro.repository.userRepository.UserRepositoryException
import java.security.KeyFactory
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.util.*
import kotlin.uuid.ExperimentalUuidApi


@Inject
class SetupResource(
    private val appConfig: AppConfig,
    private val usersManager: UsersManager
) : ApiV1() {
    private val logger = noCoLogger<SetupResource>()

    fun ping(): ApiResponse<String> {
        return ApiResponse.Ok(status = HttpStatusCode.OK, data = "pong")
    }

    fun register(request: SetupRequest.Register): ApiResponse<String> {
        return try {
            val userView = usersManager.putUser(request.username, request.email, request.password)
            ApiResponse.Ok(status = HttpStatusCode.Created, data = "User created")
        } catch (e: Exception) {
            logger.error(e)
            when (e) {
                is UserEmailAlreadyExistsException -> ApiResponse.Error(
                    status = HttpStatusCode.Conflict,
                    errorMessage = e.message
                )

                is UserNameAlreadyExistsException -> ApiResponse.Error(
                    status = HttpStatusCode.Conflict,
                    errorMessage = e.message
                )

                is UserRepositoryException -> ApiResponse.Error(
                    status = HttpStatusCode.UnprocessableEntity,
                    errorMessage = "Unknown error"
                )

                else -> ApiResponse.Error(status = HttpStatusCode.InternalServerError, errorMessage = "Unknown error")
            }
        }
    }

    context(userPrincipal: UserPrincipal.Authorized)
    fun login(): ApiResponse<String> {
        val publicKey = appConfig.jwkProvider.get("018d415b-23de-48af-bb19-ed0bc48a8d12").publicKey
        val keySpecPKCS8 = PKCS8EncodedKeySpec(Base64.getDecoder().decode(appConfig.jwtPrivateKey))
        val privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpecPKCS8)
        val token = JWT.create()
            .withAudience(appConfig.jwtAudience)
            .withIssuer(appConfig.jwtIssuer)
            .withClaim("email", userPrincipal.email)
            .withExpiresAt(Date(System.currentTimeMillis() + 36000000)) // 10 hr
            .sign(Algorithm.RSA256(publicKey as RSAPublicKey, privateKey as RSAPrivateKey))

        return ApiResponse.Ok(status = HttpStatusCode.OK, data = token)
    }

    @OptIn(ExperimentalUuidApi::class)
    context(route: Route)
    override fun buildRoute() {
        with(route) {

            get<SetupRoute.Ping> {
                val response = this@SetupResource.ping()
                call.respond(apiResponse = response)
            }

            post<SetupRoute.Register, SetupRequest.Register> { _, request ->
                val response = this@SetupResource.register(request = request)
                call.respond(apiResponse = response)
            }

            authenticate(SpuroAuthenticator.AUTH_BASIC) {
                get<SetupRoute.Login> {
                    this@SetupResource.onAuthenticate(
                        checkAccessCondition = { true }
                    ) {
                        val response = this@SetupResource.login()
                        call.respond(apiResponse = response)
                    }
                }
            }
        }
    }
}
