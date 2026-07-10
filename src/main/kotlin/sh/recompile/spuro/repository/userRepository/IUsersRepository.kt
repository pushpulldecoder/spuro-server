package sh.recompile.spuro.repository.userRepository

import sh.recompile.spuro.database.model.UserEntity
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface IUsersRepository {

    /**
     * Puts a new [UserEntity]
     * @throws UserEmailAlreadyExistsException
     * @throws UserNameAlreadyExistsException
     * @throws UserRepositoryException
     */
    fun putUser(username: String, email: String, password: String): UserEntity

    /**
     * Get [UserEntity] from id [UserEntity.id]
     * @throws UserRepositoryException
     */
    @OptIn(ExperimentalUuidApi::class)
    fun getUser(id: Uuid): UserEntity?

    /**
     * Get [UserEntity] from email [UserEntity.email]
     * @throws UserRepositoryException
     */
    fun getUser(email: String): UserEntity?

    /**
     * Checks if [email] and [password] corresponds to any [UserEntity] and returns it
     * @throws UserRepositoryException
     */
    fun validateAndGetUser(email: String, password: String): UserEntity?

    /**
     * Puts or updates user avatar
     * @return [UserEntity] with [UserEntity.avatarId] populated with avatar id
     * @throws UserRepositoryException
     */
    fun putOrUpdateUserAvatar(userId: Uuid, avatarId: Uuid): UserEntity
}