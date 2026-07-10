package sh.recompile.spuro.repository.fileRepository

import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface IFilesRepository {
    fun putOrUpdateUserAvatarFile(userId: Uuid, imageByteArray: ByteArray): Uuid
    fun getUserAvatarFile(fileId: Uuid): File?
    fun deleteUserAvatarFile(fileId: Uuid): Boolean
}