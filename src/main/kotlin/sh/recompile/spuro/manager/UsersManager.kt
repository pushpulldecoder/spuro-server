package sh.recompile.spuro.manager

import arrow.core.Either
import arrow.core.raise.either
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.repository.fileRepository.FileFormatError
import sh.recompile.spuro.repository.fileRepository.FileIOError
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.usersRepository.IUsersRepository
import sh.recompile.spuro.repository.usersRepository.UserNotFoundError
import kotlin.uuid.Uuid


@Inject
class UsersManager(
    private val usersRepository: IUsersRepository,
    private val filesRepository: IFilesRepository,
) {
    private val logger = noCoLogger<UsersManager>()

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
     * @return [ExposedSQLError] | [SError] || [Unit] if successfully creates a new user
     */
    fun putUser(username: String, email: String, password: String): Either<SError, Unit> {
        return usersRepository.putUser(username, email, password)
    }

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
    fun getUser(id: Uuid): Either<SError, UserEntity> {
        return usersRepository.getUser(id)
    }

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
    fun getUser(email: String): Either<SError, UserEntity> {
        return usersRepository.getUser(email)
    }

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
    fun validateAndGetUser(email: String, password: String): Either<SError, UserEntity> {
        return usersRepository.validateAndGetUser(email, password)
    }

    /**
     * Deletes current avatar file if present and creates new one from [imageByteArray]
     *
     * @param userId
     * @param imageByteArray Byte array of avatar file. Must be PNG or JPEG
     *
     * @throws FileFormatError
     * @throws SError
     *
     * @return [FileFormatError] | [SError] || [UserEntity] with updated value
     */
    fun updateUserAvatar(userId: Uuid, imageByteArray: ByteArray): Either<SError, UserEntity> = either {
        val storedUserEntity = getUser(id = userId).mapLeft { error ->
            when (error) {
                is UserNotFoundError -> {
                    logger.warn("User not found")
                    SError(message = "Invalid credentials")
                }

                is SError -> {
                    logger.error("Unknown error")
                    SError(message = "Unknown Error")
                }
            }
        }.bind()

        val currentAvatarFileId = storedUserEntity.avatarId
        if (currentAvatarFileId != null) deleteAvatarFile(currentAvatarFileId)

        val fileId = filesRepository.upsertUserAvatarFile(imageByteArray)
            .mapLeft { error ->
                when (error) {
                    is FileFormatError -> error
                    is FileIOError -> SError(message = error.message, exception = error.exception)
                    is SError -> error
                }
            }.bind()

        usersRepository.patchUserAvatar(userId = userId, avatarId = fileId)
            .mapLeft { error ->
                when (error) {
                    is UserNotFoundError -> SError(message = "Invalid credentials")
                    is SError -> SError(message = "Unknown Error")
                }
            }.bind()
    }

    /**
     * Delete avatar file [fileId]
     *
     * @param fileId File name to delete
     *
     * @throws FileIOError
     * @throws SError
     *
     * @return [FileIOError] | [SError] || [Unit] if successfully deleted
     */
    fun deleteAvatarFile(fileId: Uuid): Either<SError, Unit> {
        return filesRepository.deleteUserAvatarFile(fileId)
    }
}
