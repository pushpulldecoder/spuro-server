package sh.recompile.spuro.repository.usersRepository.usersRepositoryError


sealed class UserAuthError {
    data class UnknownError(val message: String = "Unknown error", val exception: Exception? = null) : UserAuthError()
    data object UserNotFound : UserAuthError()
    data object InvalidUserCredentials : UserAuthError()
}
