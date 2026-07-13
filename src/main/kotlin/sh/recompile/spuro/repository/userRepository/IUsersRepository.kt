package sh.recompile.spuro.repository.userRepository

import sh.recompile.spuro.database.model.UserModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface IUsersRepository {

    /**
     * Puts a new [UserModel]
     * @throws UserEmailAlreadyExistsException
     * @throws UserNameAlreadyExistsException
     * @throws UserRepositoryException
     */
    fun putUser(username: String, email: String, password: String): UserModel

    /**
     * Get [UserModel] from id [UserModel.id]
     * @throws UserRepositoryException
     */
    @OptIn(ExperimentalUuidApi::class)
    fun getUser(id: Uuid): UserModel?

    /**
     * Get [UserModel] from email [UserModel.email]
     * @throws UserRepositoryException
     */
    fun getUser(email: String): UserModel?

    /**
     * Checks if [email] and [password] corresponds to any [UserModel] and returns it
     * @throws UserRepositoryException
     */
    fun validateAndGetUser(email: String, password: String): UserModel?

    /**
     * Puts or updates user avatar
     * @return [UserModel] with [UserModel.avatarId] populated with avatar id
     * @throws UserRepositoryException
     */
    fun putOrUpdateUserAvatar(userId: Uuid, avatarId: Uuid): UserModel
}