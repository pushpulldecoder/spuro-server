package sh.recompile.spuro.repository.usersRepository.usersRepositoryError


sealed class PutUserError {

    data class UnknownError(val message: String = "Unknown error", val exception: Exception? = null) : PutUserError()

    data class EmailAlreadyExists(val email: String) : PutUserError() {
        val message: String = "User email $email already exists"
    }

    data class NameAlreadyExists(val name: String) : PutUserError() {
        val message: String = "User name $name already exists"
    }
}
