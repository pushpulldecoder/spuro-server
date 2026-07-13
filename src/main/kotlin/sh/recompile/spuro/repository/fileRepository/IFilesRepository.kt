package sh.recompile.spuro.repository.fileRepository

import arrow.core.raise.context.Raise
import sh.recompile.spuro.repository.fileRepository.filesRepositoryError.UpsertAvatarError
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface IFilesRepository {
    context(error: Raise<UpsertAvatarError>)
    fun upsertUserAvatarFile(userId: Uuid, imageByteArray: ByteArray): Uuid

    fun getUserAvatarFile(fileId: Uuid): File?

    fun deleteUserAvatarFile(fileId: Uuid): Boolean
}