package sh.recompile.spuro.repository.usersRepository

import arrow.core.raise.Raise
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.sError.SError
import kotlin.uuid.Uuid


interface IUsersRepository {

    /**
     * Puts a new [UserEntity]
     *
     * @param username Must be unique
     * @param email Must be unique
     * @param password Must be valid
     *
     * @throws UsernameConflictError
     * @throws UserEmailConflictError
     * @throws ExposedSQLError
     * @throws SError
     *
     * @return Unit if successfully creates a new user
     */
    context(error: Raise<SError>)
    fun putUser(username: String, email: String, password: String)

    /**
     * Get [UserEntity] from id [UserEntity.id]
     *
     * @param id [UserEntity.id] to locate
     *
     * @throws UserNotFoundError User with [UserEntity.id] not found
     * @throws SError Uncaught exception
     *
     * @return [UserEntity]
     */
    context(error: Raise<SError>)
    fun getUser(id: Uuid): UserEntity

    /**
     * Get [UserEntity] from email [UserEntity.email]
     *
     * @param email [UserEntity.email] to locate
     *
     * @throws UserNotFoundError User with [UserEntity.email] not found
     * @throws SError Uncaught exception
     *
     * @return [UserEntity]
     */
    context(error: Raise<SError>)
    fun getUser(email: String): UserEntity

    /**
     * Updates [UserEntity.avatarId] with a new value
     *
     * @param userId
     * @param avatarId New [UserEntity.avatarId]
     *
     * @throws UserNotFoundError
     * @throws SError
     *
     * @return [UserEntity] with updated value
     */
    context(error: Raise<SError>)
    fun patchUserAvatar(userId: Uuid, avatarId: Uuid): UserEntity

    /**
     * Checks if [email] and [password] corresponds to any [UserEntity] and returns it
     *
     * @param email Email to validate
     * @param  password Plain password to validate
     *
     * @throws UserNotFoundError
     * @throws InvalidUserCredentials
     * @throws SError
     *
     * @return [UserEntity]
     */
    context(error: Raise<SError>)
    fun validateAndGetUser(email: String, password: String): UserEntity
}