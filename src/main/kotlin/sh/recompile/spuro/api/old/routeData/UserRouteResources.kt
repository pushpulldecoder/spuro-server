package sh.recompile.spuro.api.old.routeData

import io.ktor.resources.Resource
import kotlinx.serialization.Serializable


@Resource(path = "user")
class UserRoute() {
    @Resource(path = "new")
    class New(val parent: UserRoute = UserRoute())

    @Resource(path = "login")
    class Login(val parent: UserRoute = UserRoute())

    @Resource(path = "ping")
    class Ping(val parent: UserRoute = UserRoute())

    @Resource(path = "upload-profile-picture")
    class UploadProfilePicture(val parent: UserRoute = UserRoute())

    @Resource(path = "profile-picture")
    class ProfilePicture(val parent: UserRoute = UserRoute())
}

@Serializable
data class UserRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

