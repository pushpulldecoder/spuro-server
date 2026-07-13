package sh.recompile.spuro.repository.usersRepository


open class UserRepositoryException(override val message: String) : RuntimeException()

class UserEmailAlreadyExistsException(email: String) : UserRepositoryException(message = "User email $email is already taken")
class UserNameAlreadyExistsException(name: String) : UserRepositoryException(message = "User name $name is already taken")
