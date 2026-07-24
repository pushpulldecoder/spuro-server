package sh.recompile.spuro.repository.usersRepository

import arrow.core.Either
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
     * @return [UsernameConflictError] | [UserEmailConflictError] | [ExposedSQLError] | [SError] || [Unit] if successfully creates a new user
     */
    fun putUser(username: String, email: String, password: String): Either<SError, Unit>
    /**
     * Get [UserEntity] from id [UserEntity.id]
     *
     * @param id [UserEntity.id] to locate
     *
     * @throws UserNotFoundError User with [UserEntity.id] not found
     * @throws SError Uncaught exception
     *
     * @return [UserNotFoundError] | [SError] || [UserEntity]
     */
    fun getUser(id: Uuid): Either<SError, UserEntity>

    /**
     * Get [UserEntity] from email [UserEntity.email]
     *
     * @param email [UserEntity.email] to locate
     *
     * @throws UserNotFoundError User with [UserEntity.email] not found
     * @throws SError Uncaught exception
     *
     * @return [UserNotFoundError] | [SError] || [UserEntity]
     */
    fun getUser(email: String): Either<SError, UserEntity>

    /**
     * Updates [UserEntity.avatarId] with a new value
     *
     * @param userId
     * @param avatarId New [UserEntity.avatarId]
     *
     * @throws UserNotFoundError
     * @throws SError
     *
     * @return [SError] | [UserNotFoundError] || [UserEntity] with updated value
     */
    fun patchUserAvatar(userId: Uuid, avatarId: Uuid): Either<SError, UserEntity>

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
     * @return [UserNotFoundError] | [InvalidUserCredentials] | [SError] || [UserEntity]
     */
    fun validateAndGetUser(email: String, password: String): Either<SError, UserEntity>
}