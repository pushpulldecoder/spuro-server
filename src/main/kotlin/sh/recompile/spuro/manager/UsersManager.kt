package sh.recompile.spuro.manager

import dev.zacsweers.metro.Inject
import sh.recompile.spuro.database.model.UserModel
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
    fun getUser(id: Uuid): UserModel? {
        return usersRepository.getUser(id)
    }

    fun getUser(email: String): UserModel? {
        return usersRepository.getUser(email)
    }

    fun validateAndGetUser(email: String, password: String): UserModel? {
        return usersRepository.validateAndGetUser(email, password)
    }

    fun putUser(username: String, email: String, password: String): UserModel {
        return usersRepository.putUser(username, email, password)
    }

    fun updateUserAvatar(userId: Uuid, imageByteArray: ByteArray): UserModel {
        val currentAvatarFileId = getUser(userId)?.avatarId
        if (currentAvatarFileId != null) deleteAvatarFile(currentAvatarFileId)
        val fileId = filesRepository.putOrUpdateUserAvatarFile(userId, imageByteArray)
        return usersRepository.putOrUpdateUserAvatar(userId, fileId)
    }

    fun deleteAvatarFile(fileId: Uuid): Boolean {
        return filesRepository.deleteUserAvatarFile(fileId)
    }
}
