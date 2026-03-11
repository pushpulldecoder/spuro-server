package sh.recompile.spuro.api.old.routeData

import io.ktor.resources.Resource
import kotlinx.serialization.Serializable


@Resource(path = "register")
class RootRegisterRes() {
    companion object {
        @Serializable
        data class RootRegisterRequest(
            val username: String,
            val email: String,
            val password: String
        )
    }
}

@Resource(path = "login")
class RootLoginRes()

@Resource(path = "ping")
class RootPingRes()
