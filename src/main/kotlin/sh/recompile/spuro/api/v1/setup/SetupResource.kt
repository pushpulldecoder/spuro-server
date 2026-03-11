package sh.recompile.spuro.api.v1.setup

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal1
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.manager.UserManager
import sh.recompile.spuro.repository.userRepository.UserEmailAlreadyExistsException
import sh.recompile.spuro.repository.userRepository.UserNameAlreadyExistsException
import java.security.KeyFactory
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.util.*
import kotlin.uuid.ExperimentalUuidApi


class SetupResource : ApiV1(), KoinComponent {
    private val logger = noCoLogger<SetupResource>()
    val appConfig: AppConfig by inject()

    val userManager: UserManager by inject()

    fun ping(): ApiResponse<String> {
        return ApiResponse.Ok(status = HttpStatusCode.OK, data = "pong")
    }

    fun register(request: SetupRequest.Register): ApiResponse<String> {
        try {
            val userView = userManager.putUser(request.username, request.email, request.password)
            return ApiResponse.Ok(status = HttpStatusCode.Created, data = "User created")
        } catch (e: UserEmailAlreadyExistsException) {
            logger.error("User email already exists : {email}", request.email)
            return ApiResponse.Error(status = HttpStatusCode.Conflict, errorMessage = e.message)
        } catch (e: UserNameAlreadyExistsException) {
            logger.error("User name already exists : {username}", request.username)
            return ApiResponse.Error(status = HttpStatusCode.Conflict, errorMessage = e.message)
        } catch (e: Exception) {
            logger.error(e)
            return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unknown error")
        }

        try {
            val userView = userManager.putUser(request.username, request.email, request.password)
            return ApiResponse.Ok(status = HttpStatusCode.Created, data = "User created")
        } catch (e: UserEmailAlreadyExistsException) {
            logger.error("User email already exists : {email}", request.email)
            return ApiResponse.Error(status = HttpStatusCode.Conflict, errorMessage = e.message)
        } catch (e: UserNameAlreadyExistsException) {
            logger.error("User name already exists : {username}", request.username)
            return ApiResponse.Error(status = HttpStatusCode.Conflict, errorMessage = e.message)
        } catch (e: Exception) {
            logger.error(e)
            return ApiResponse.Error(status = HttpStatusCode.UnprocessableEntity, errorMessage = "Unknown error")
        }
    }

    fun login(userPrincipal: UserPrincipal1.Authorized): ApiResponse<String> {
        val publicKey = appConfig.jwkProvider.get("018d415b-23de-48af-bb19-ed0bc48a8d12").publicKey
        val keySpecPKCS8 = PKCS8EncodedKeySpec(Base64.getDecoder().decode(appConfig.jwtPrivateKey))
        val privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpecPKCS8)
        val token = JWT.create()
            .withAudience(appConfig.jwtAudience)
            .withIssuer(appConfig.jwtIssuer)
            .withClaim("email", userPrincipal.email)
            .withExpiresAt(Date(System.currentTimeMillis() + 3600000)) // 1 hr
            .sign(Algorithm.RSA256(publicKey as RSAPublicKey, privateKey as RSAPrivateKey))

        return ApiResponse.Ok(status = HttpStatusCode.OK, data = token)
    }
}

@OptIn(ExperimentalUuidApi::class)
fun Route.setupResource() {
    val setupResource = SetupResource()

    get<SetupRoute.Ping> {
        val response = setupResource.ping()
        call.respond(apiResponse = response)
    }

    post<SetupRoute.Register, SetupRequest.Register> { _, request ->
        val response = setupResource.register(request = request)
        call.respond(apiResponse = response)
    }

    authenticate(SpuroAuthenticator.AUTH_BASIC) {
        get<SetupRoute.Login> {
            setupResource.onAuthenticate(routingContext = this) { userPrincipal ->
                val response = setupResource.login(userPrincipal = userPrincipal)
                call.respond(apiResponse = response)
            }
        }
    }
}
