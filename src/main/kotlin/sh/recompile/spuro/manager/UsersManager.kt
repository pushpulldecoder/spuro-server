package sh.recompile.spuro.manager

import dev.zacsweers.metro.Inject
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.userRepository.IUsersRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class UsersManager(
    private val usersRepository: IUsersRepository,
    private val filesRepository: IFilesRepository,
) {
    fun getUser(id: Uuid): UserEntity? {
        return usersRepository.getUser(id)
    }

    fun getUser(email: String): UserEntity? {
        return usersRepository.getUser(email)
    }

    fun validateAndGetUser(email: String, password: String): UserEntity? {
        return usersRepository.validateAndGetUser(email, password)
    }

    fun putUser(username: String, email: String, password: String): UserEntity {
        return usersRepository.putUser(username, email, password)
    }

    fun updateUserAvatar(userId: Uuid, imageByteArray: ByteArray): UserEntity {
        val currentAvatarFileId = getUser(userId)?.avatarId
        if (currentAvatarFileId != null) deleteAvatarFile(currentAvatarFileId)
        val fileId = filesRepository.putOrUpdateUserAvatarFile(userId, imageByteArray)
        return usersRepository.putOrUpdateUserAvatar(userId, fileId)
    }

    fun deleteAvatarFile(fileId: Uuid): Boolean {
        return filesRepository.deleteUserAvatarFile(fileId)
    }
}
