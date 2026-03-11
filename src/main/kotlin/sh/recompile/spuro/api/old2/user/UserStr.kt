package sh.recompile.spuro.api.old2.user

import io.ktor.resources.*
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.old2.ApiV1Utils

@Resource(path = "${ApiV1Utils.BASE_PATH}/user")
class UserStr() {
    @Resource(path = "profile")
    class Profile(val parent: UserStr = UserStr()) {
        companion object {
            @Serializable
            data class Response(
                val username: String,
                val email: String,
                val avatar: String? = null,
            )
        }
    }

    @Resource(path = "avatar")
    class UserAvatar(val parent: UserStr = UserStr())

    @Resource(path = "export")
    class Export(
        val parent: UserStr = UserStr(),
        val device: String,
        val provider: String,
        val start: String,
        val end: String
    )
}