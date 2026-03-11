package sh.recompile.spuro.authenticator

import sh.recompile.spuro.database.model.ResourcePermission
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
sealed class UserPrincipal {

    abstract val userId: Uuid?

    data class TokenAuth(val token: String, override val userId: Uuid?) : UserPrincipal()

    data class BasicAuth(val email: String, override val userId: Uuid?) : UserPrincipal()

    data class JwtAuth(val email: String, override val userId: Uuid?) : UserPrincipal()

    data object Unauthorized : UserPrincipal() {
        override val userId: Uuid? = null
    }
}

@OptIn(ExperimentalUuidApi::class)
sealed class UserPrincipal1 {
    sealed class Authorized : UserPrincipal1() {
        abstract val userId: Uuid
        abstract val email: String

        abstract val permissions: List<Int>

//        data class ApiKeyAuth(override val userId: Uuid, override val email: String, override val permissions: List<ResourcePermission>) : Authorized()
        data class ApiKeyAuth(override val userId: Uuid, override val email: String, override val permissions: List<Int>) : Authorized()
        data class BasicAuth(override val userId: Uuid, override val email: String, override val permissions: List<Int> = listOf(ResourcePermission.AllRoute.id)) : Authorized()
        data class JwtAuth(override val userId: Uuid, override val email: String, override val permissions: List<Int> = listOf(ResourcePermission.AllRoute.id)) : Authorized()
    }

    data object Unauthorized : UserPrincipal1()
}
