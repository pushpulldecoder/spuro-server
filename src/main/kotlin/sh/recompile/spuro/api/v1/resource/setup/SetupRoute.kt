package sh.recompile.spuro.api.v1.resource.setup

import io.ktor.resources.*
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.v1.ApiV1


@Resource(path = ApiV1.BASE_PATH)
class SetupRoute {
    @Resource(path = "ping")
    data class Ping(val parent: SetupRoute = SetupRoute())

    @Resource(path = "register")
    data class Register(val parent: SetupRoute = SetupRoute())

    @Resource(path = "login")
    data class Login(val parent: SetupRoute = SetupRoute())
}

object SetupRequest {
    @Serializable
    data class Register(val username: String, val email: String, val password: String)
}
