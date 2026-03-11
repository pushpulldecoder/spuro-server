package sh.recompile.spuro.api.old2.setup

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.application.AppConfig
import java.security.KeyFactory
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.util.*
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
fun Route.setupRoute() {
//    val appConfig: AppConfig by inject()
//    val userRepository: UserRepository by inject()
//    val apiKeyRepository: ApiKeyRepository by inject()
//
//    authenticate(SpuroAuthenticator.AUTH_JWT) {
//        get<SetupStr.Ping> {
//            call.respond(status = HttpStatusCode.OK, "pong")
//        }
//    }
//
//    authenticate(SpuroAuthenticator.AUTH_BASIC, strategy = AuthenticationStrategy.FirstSuccessful) {
//        get<SetupStr.Login> {
//            val userPrincipal: UserPrincipal.BasicAuth? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) {
//                call.respond(status = HttpStatusCode.Unauthorized, message = "Invalid email or password.")
//                return@get
//            } else {
//                val publicKey = appConfig.jwkProvider.get("018d415b-23de-48af-bb19-ed0bc48a8d12").publicKey
//                val keySpecPKCS8 = PKCS8EncodedKeySpec(Base64.getDecoder().decode(appConfig.jwtPrivateKey))
//                val privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpecPKCS8)
//                val token = JWT.create()
//                    .withAudience(appConfig.jwtAudience)
//                    .withIssuer(appConfig.jwtIssuer)
//                    .withClaim("email", userPrincipal.email)
//                    .withExpiresAt(Date(System.currentTimeMillis() + 3600000)) // 1 hr
//                    .sign(Algorithm.RSA256(publicKey as RSAPublicKey, privateKey as RSAPrivateKey))
//                call.respond(hashMapOf("token" to token))
//            }
//        }
//    }
}

