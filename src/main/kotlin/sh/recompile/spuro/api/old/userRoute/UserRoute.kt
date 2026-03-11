package sh.recompile.spuro.api.old.userRoute

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.old.routeData.RootLoginRes
import sh.recompile.spuro.api.old.routeData.RootPingRes
import sh.recompile.spuro.api.old.routeData.RootRegisterRes
import sh.recompile.spuro.api.old.routeData.RootRegisterRes.Companion.RootRegisterRequest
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
fun Route.userRoute() {
//    val appConfig: AppConfig by inject()
//    val userRepository: UserRepository by inject()
//    val tokerRepository: ApiKeyRepository by inject()
//
//    get {
//        this.call.respond(status = HttpStatusCode.OK, message = "Hello World")
//    }
//
//    post<RootRegisterRes, RootRegisterRequest> { newUser, userRequest ->
//        val userId = userRepository.createNewUser(userName = userRequest.username, userEmail = userRequest.email, userRequest.password)
//        val newToken = tokerRepository.createToken(userId = userId.value)
//        this.call.respond(status = HttpStatusCode.OK, message = newToken)
//    }
//
//    authenticate(SpuroAuthenticator.AUTH_BASIC, strategy = AuthenticationStrategy.FirstSuccessful) {
//        post<RootLoginRes, String> { _, _ ->
//            val userPrincipal: UserPrincipal.BasicAuth? = this.call.principal()
//            if (userPrincipal == null) {
//                call.respond(status = HttpStatusCode.Unauthorized, message = "Invalid email or password.")
//                return@post
//            } else {
//                val publicKey = appConfig.jwkProvider.get("018d415b-23de-48af-bb19-ed0bc48a8d12").publicKey
//                val keySpecPKCS8 = PKCS8EncodedKeySpec(Base64.getDecoder().decode(appConfig.jwtPrivateKey))
//                val privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpecPKCS8)
//                val token = JWT.create()
//                    .withAudience(appConfig.jwtAudience)
//                    .withIssuer(appConfig.jwtIssuer)
//                    .withClaim("email", userPrincipal.email)
//                    .withExpiresAt(Date(System.currentTimeMillis() + 60000)) // 1 minute
//                    .sign(Algorithm.RSA256(publicKey as RSAPublicKey, privateKey as RSAPrivateKey))
//                call.respond(hashMapOf("token" to token))
//
//            }
//        }
//    }
//
//    authenticate(SpuroAuthenticator.AUTH_JWT) {
//        //    authenticate(SpuroAuthenticator.AUTH_JWT) {
//        get<RootPingRes> {
//            call.respond(status = HttpStatusCode.OK, "pong")
////            val userPrincipal: UserPrincipal? = this.call.principal()
////            val userId = userPrincipal?.uuid
////
////            if (userId == null) call.respond(status = HttpStatusCode.Unauthorized, "Email or password incorrect")
////            else call.respond(status = HttpStatusCode.OK, "pong")
//        }
//
//
//        put(path = "user/upload-profile-picture") {
//
//        }
//
//        post(path = "user/upload-profile-picture") {
//
//        }
//    }
//
////    authenticate(SpuroAuthenticator.AUTH_JWT, strategy = AuthenticationStrategy.FirstSuccessful) {
////        authenticate(SpuroAuthenticator.AUTH_BASIC, strategy = AuthenticationStrategy.FirstSuccessful) {
////            authenticate(SpuroAuthenticator.AUTH_TOKEN, strategy = AuthenticationStrategy.FirstSuccessful) {
////            }
////        }
////    }
}
