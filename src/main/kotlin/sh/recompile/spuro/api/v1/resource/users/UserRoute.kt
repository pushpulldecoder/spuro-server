package sh.recompile.spuro.api.v1.resource.users

import io.ktor.resources.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import sh.recompile.spuro.api.v1.ApiV1
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Resource(path = "${ApiV1.BASE_PATH}/user")
class UserRoute {
    @Resource(path = "ping")
    data class Ping(val parent: UserRoute = UserRoute())

    @Resource(path = "profile")
    data class Profile(val parent: UserRoute = UserRoute())

    @Resource(path = "avatar")
    data class Avatar(val parent: UserRoute = UserRoute())

    @Resource(path = "api")
    data class ApiKey(val parent: UserRoute = UserRoute()) {
        @Resource(path = "{name}")
        data class ApiKeyId(val parent: ApiKey = ApiKey(), val name: String)
    }
}

object UserResponse {
    @OptIn(ExperimentalUuidApi::class)
    @Serializable
    data class Profile(
        val username: String,
        val email: String,
        val avatarId: Uuid?
    )

    @Serializable
    data class ApiKeyPermissions(
        @SerialName(value = "key_name") val keyName: String,
        @SerialName(value = "permissions") val permissions: List<Int>
    )
}
