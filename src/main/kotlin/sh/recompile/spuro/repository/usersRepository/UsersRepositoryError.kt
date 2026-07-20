package sh.recompile.spuro.repository.usersRepository

import sh.recompile.spuro.extensions.sError.SError


data object UsernameConflictError : SError()
data object UserEmailConflictError : SError()

data class ExposedSQLError(override val message: String? = null, override val exception: Exception? = null) : SError()

data class UserNotFoundError(override val message: String? = null) : SError()

data object InvalidUserCredentials : SError()
