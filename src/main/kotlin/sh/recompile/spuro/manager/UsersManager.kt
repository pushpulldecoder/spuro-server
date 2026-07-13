package sh.recompile.spuro.manager

import arrow.core.raise.Raise
import arrow.core.raise.context.withError
import dev.zacsweers.metro.Inject
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.fileRepository.filesRepositoryError.UpsertAvatarError
import sh.recompile.spuro.repository.usersRepository.IUsersRepository
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.GetUserError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.UserAuthError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PatchUserError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PutUserError
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class UsersManager(
    private val usersRepository: IUsersRepository,
    private val filesRepository: IFilesRepository,
) {

    context(error: Raise<GetUserError>)
    fun getUser(id: Uuid): UserEntity {
        return usersRepository.getUser(id)
    }

    context(error: Raise<GetUserError>)
    fun getUser(email: String): UserEntity {
        return usersRepository.getUser(email)
    }

    context(error: Raise<UserAuthError>)
    fun validateAndGetUser(email: String, password: String): UserEntity {
        return usersRepository.validateAndGetUser(email, password)
    }

    context(error: Raise<PutUserError>)
    fun putUser(username: String, email: String, password: String) {
        return usersRepository.putUser(username, email, password)
    }

    context(error: Raise<UpsertAvatarError>)
    fun updateUserAvatar(userId: Uuid, imageByteArray: ByteArray): UserEntity {
        val userEntity = withError(
            block = { getUser(id = userId) },
            transform = { getUserError: GetUserError ->
                when(getUserError) {
                    is GetUserError.UserNotFound -> UpsertAvatarError.UnknownError(message = "Invalid credentials")
                    is GetUserError.UnknownError ->  UpsertAvatarError.UnknownError(message = "Unknown Error")
                }
            },
        )

        val currentAvatarFileId = userEntity.avatarId
        if (currentAvatarFileId != null) deleteAvatarFile(currentAvatarFileId)

        val fileId = withError(
            block = { filesRepository.upsertUserAvatarFile(userId, imageByteArray) },
            transform = { upsertAvatarError: UpsertAvatarError -> upsertAvatarError },
        )

        val patchedUserEntity = withError(
            block = { usersRepository.patchUserAvatar(userId = userId, avatarId = fileId) },
            transform = { patchUserError: PatchUserError ->
                when(patchUserError) {
                    is PatchUserError.UserNotFound -> UpsertAvatarError.UnknownError(message = "Invalid credentials")
                    is PatchUserError.UnknownError -> UpsertAvatarError.UnknownError(message = "Unknown Error")
                }
            },
        )

        return patchedUserEntity
    }

    fun deleteAvatarFile(fileId: Uuid): Boolean {
        return filesRepository.deleteUserAvatarFile(fileId)
    }
}
