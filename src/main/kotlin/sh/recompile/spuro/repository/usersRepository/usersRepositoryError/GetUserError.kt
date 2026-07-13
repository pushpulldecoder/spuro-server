package sh.recompile.spuro.repository.usersRepository.usersRepositoryError


sealed class GetUserError {

    data class UnknownError(val message: String = "Unknown error", val exception: Exception? = null) : GetUserError()
    data object UserNotFound : GetUserError()
}

