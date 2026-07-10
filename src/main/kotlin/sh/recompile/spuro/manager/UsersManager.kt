package sh.recompile.spuro.manager

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.userRepository.IUsersRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class UsersManager : KoinComponent {

    val usersRepository: IUsersRepository by inject()
    val filesRepository: IFilesRepository by inject()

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
