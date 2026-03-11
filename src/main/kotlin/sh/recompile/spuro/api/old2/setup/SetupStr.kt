package sh.recompile.spuro.api.old2.setup

import io.ktor.resources.*
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.old2.ApiV1Utils


@Resource(path = "${ApiV1Utils.BASE_PATH}")
class SetupStr() {
    @Resource(path = "register")
    class Register(val parent: SetupStr = SetupStr()) {
        companion object {
            @Serializable
            data class Request(
                val username: String,
                val email: String,
                val password: String
            )
        }
    }

    @Resource(path = "login")
    class Login(val parent: SetupStr = SetupStr())

    @Resource(path = "ping")
    class Ping(val parent: SetupStr = SetupStr())
}
