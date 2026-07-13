package sh.recompile.spuro.repository.usersRepository.usersRepositoryError


sealed class PatchUserError {

    data class UnknownError(val message: String = "Unknown error", val exception: Exception? = null) : PatchUserError()

    data object UserNotFound : PatchUserError()
}
