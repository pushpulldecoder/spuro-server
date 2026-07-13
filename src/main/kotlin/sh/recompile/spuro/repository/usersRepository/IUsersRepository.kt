package sh.recompile.spuro.repository.usersRepository

import arrow.core.raise.Raise
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.GetUserError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.UserAuthError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PatchUserError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PutUserError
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
    context(error: Raise<PutUserError>)
    fun putUser(username: String, email: String, password: String)

    /**
     * Get [UserEntity] from id [UserEntity.id]
     * @throws UserRepositoryException
     */
    @OptIn(ExperimentalUuidApi::class)
    context(error: Raise<GetUserError>)
    fun getUser(id: Uuid): UserEntity

    /**
     * Get [UserEntity] from email [UserEntity.email]
     * @throws UserRepositoryException
     */
    context(error: Raise<GetUserError>)
    fun getUser(email: String): UserEntity

    /**
     * Checks if [email] and [password] corresponds to any [UserEntity] and returns it
     * @throws UserRepositoryException
     */
    context(error: Raise<UserAuthError>)
    fun validateAndGetUser(email: String, password: String): UserEntity

    /**
     * Puts or updates user avatar
     * @return [UserEntity] with [UserEntity.avatarId] populated with avatar id
     * @throws UserRepositoryException
     */
    context(error: Raise<PatchUserError>)
    fun patchUserAvatar(userId: Uuid, avatarId: Uuid): UserEntity
}