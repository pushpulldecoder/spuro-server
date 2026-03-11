package sh.recompile.spuro.api.old2.user

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject
import sh.recompile.spuro.api.old2.setup.SetupStr
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.module.export.ExportManager
import java.time.OffsetDateTime
import kotlin.uuid.ExperimentalUuidApi


@OptIn(ExperimentalUuidApi::class)
fun Route.userRoute() {
//    val json = Json
//    val appConfig: AppConfig by inject()
//    val userRepository: UserRepository by inject()
//    val apiKeyRepository: ApiKeyRepository by inject()
//    val fileManager: FileManager by inject()
//    val exportManager: ExportManager by inject()
//
//    post<SetupStr.Register, SetupStr.Register.Companion.Request> { _, request ->
////        !!! Validate input
//        val userId =
//            userRepository.createNewUser(userName = request.username, userEmail = request.email, request.password)
//        val newToken = apiKeyRepository.createToken(userId = userId.value)
//        this.call.respond(status = HttpStatusCode.Created, message = newToken)
//    }
//
//    authenticate(SpuroAuthenticator.AUTH_JWT) {
//        get<UserStr.Profile> {
//            val userPrincipal: UserPrincipal? = this.call.principal()
//            val userId = userPrincipal?.userId
//
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val userObj = userRepository.getUserFromId(userId = userId)
//                if (userObj == null) this.call.respond(HttpStatusCode.NoContent)
//                else {
//                    val profile = UserStr.Profile.Companion.Response(
//                        username = userObj.username,
//                        email = userObj.email,
//                        avatar = "userObj.avatarId"
//                    )
//                    this.call.respond(HttpStatusCode.OK, json.encodeToString(profile))
//                }
//            }
//        }
//
//        put<UserStr.UserAvatar, ByteArray> { _, data ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//
//            val userId = userPrincipal?.userId
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                try {
//                    val isSuccess = userRepository.putUserProfilePicture(uuid = userId, data = data)
//                    if (isSuccess) this.call.respond(HttpStatusCode.OK)
//                    else this.call.respond(
//                        status = HttpStatusCode.UnsupportedMediaType,
//                        message = "Profile picture upload failed. Only png and jpeg formats are supported"
//                    )
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    call.respond(HttpStatusCode.UnsupportedMediaType)
//                }
//            }
//        }
//
//        get<UserStr.UserAvatar> {
//            val userPrincipal: UserPrincipal? = this.call.principal()
//
//            val userId = userPrincipal?.userId
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val file = userRepository.getUserProfilePicture(uuid = userId)
//                if (file == null) this.call.respond(HttpStatusCode.NoContent)
//                else this.call.respond(HttpStatusCode.OK, file.readBytes())
//            }
//        }
//
//        get<UserStr.Export> { exportRequest ->
//            val userPrincipal: UserPrincipal? = this.call.principal()
//
//            val userId = userPrincipal?.userId
//            if (userId == null) this.call.respond(HttpStatusCode.Unauthorized)
//            else {
//                val (startTimestamp, endTimestamp) = try {
//                    val startTimestamp = OffsetDateTime.parse(exportRequest.start)
//                    val endTimestamp = OffsetDateTime.parse(exportRequest.start)
//                    startTimestamp to endTimestamp
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    this.call.respond(status = HttpStatusCode.BadRequest, message = "Unable to parse timestamp")
//                    return@get
//                }
//
//                exportManager.export(
//                    device = exportRequest.device,
//                    provider = exportRequest.provider,
//                    start = startTimestamp,
//                    end = endTimestamp,
//                )
//            }
//        }
//    }
}
