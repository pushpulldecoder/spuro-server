package sh.recompile.spuro.manager

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.database.table.UserEntity
import sh.recompile.spuro.repository.fileRepository.IFileRepository
import sh.recompile.spuro.repository.userRepository.IUserRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class UserManager : KoinComponent {

    val userRepository: IUserRepository by inject()
    val fileRepository: IFileRepository by inject()

    fun getUser(id: Uuid): UserEntity? {
        return userRepository.getUser(id)
    }

    fun getUser(email: String): UserEntity? {
        return userRepository.getUser(email)
    }

    fun validateAndGetUser(email: String, password: String): UserEntity? {
        return userRepository.validateAndGetUser(email, password)
    }

    fun putUser(username: String, email: String, password: String): UserEntity {
        return userRepository.putUser(username, email, password)
    }

    fun updateUserAvatar(userId: Uuid, imageByteArray: ByteArray): UserEntity {
        val currentAvatarFileId = getUser(userId)?.avatarId
        if (currentAvatarFileId != null) deleteAvatarFile(currentAvatarFileId)
        val fileId = fileRepository.putOrUpdateUserAvatarFile(userId, imageByteArray)
        return userRepository.putOrUpdateUserAvatar(userId, fileId)
    }

    fun deleteAvatarFile(fileId: Uuid): Boolean {
        return fileRepository.deleteUserAvatarFile(fileId)
    }
}
