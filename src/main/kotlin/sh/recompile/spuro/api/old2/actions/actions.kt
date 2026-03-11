package sh.recompile.spuro.api.old2.actions

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import sh.recompile.spuro.authenticator.SpuroAuthenticator


//fun Route.actions() {
//    val userRepository: UserRepository by inject()
//
//    authenticate(SpuroAuthenticator.AUTH_JWT) {
//        post<ActionsStr.Unstage, Any> { _, request ->
//            this.call.respond(HttpStatusCode.OK)
//        }
//    }
//}
