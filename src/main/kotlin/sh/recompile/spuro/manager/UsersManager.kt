package sh.recompile.spuro.manager

import arrow.core.raise.Raise
import arrow.core.raise.context.withError
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.extensions.sError.withErrorAndLog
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

    context(error: Raise<SError>)
    fun putUser(username: String, email: String, password: String) {
        return usersRepository.putUser(username, email, password)
    }

    /**
     * Get user from [UserEntity.id]
     * @throws [UserNotFoundError]
     */
    context(error: Raise<SError>)
    fun getUser(id: Uuid): UserEntity {
        return usersRepository.getUser(id)
    }

    context(error: Raise<SError>)
    fun getUser(email: String): UserEntity {
        return usersRepository.getUser(email)
    }

    context(error: Raise<SError>)
    fun validateAndGetUser(email: String, password: String): UserEntity {
        return usersRepository.validateAndGetUser(email, password)
    }

    /**
     * @throws FileFormatError
     * @throws FileIOError
     * @throws SError
     */
    context(error: Raise<SError>)
    fun updateUserAvatar(userId: Uuid, imageByteArray: ByteArray): UserEntity {
        val storedUserEntity = withErrorAndLog(
            block = { getUser(id = userId) },
            log = { error ->
                when (error) {
                    is UserNotFoundError -> logger.warn("User not found")
                    is SError -> logger.error("Unknown error")
                }
            },
            transform = { error: SError ->
                when (error) {
                    is UserNotFoundError -> SError(message = "Invalid credentials")
                    is SError -> SError(message = "Unknown Error")
                }
            },
        )

        val currentAvatarFileId = storedUserEntity.avatarId
        if (currentAvatarFileId != null) deleteAvatarFile(currentAvatarFileId)

        val fileId = withError(
            block = { filesRepository.upsertUserAvatarFile(imageByteArray) },
            transform = { error ->
                when (error) {
                    is FileFormatError -> error
                    is FileIOError -> SError(message = error.message, exception = error.exception)
                    is SError -> error
                }
            },
        )

        val patchedUserEntity = withError(
            block = { usersRepository.patchUserAvatar(userId = userId, avatarId = fileId) },
            transform = { error ->
                when (error) {
                    is UserNotFoundError -> SError(message = "Invalid credentials")
                    is SError -> SError(message = "Unknown Error")
                }
            },
        )

        return patchedUserEntity
    }

    context(raise: Raise<SError>)
    fun deleteAvatarFile(fileId: Uuid) {
        return filesRepository.deleteUserAvatarFile(fileId)
    }
}
