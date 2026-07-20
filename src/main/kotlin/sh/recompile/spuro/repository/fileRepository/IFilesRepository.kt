package sh.recompile.spuro.repository.fileRepository

import arrow.core.raise.context.Raise
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.sError.SError
import java.io.File
import kotlin.uuid.Uuid


interface IFilesRepository {

    /**
     * Saves a new file with [imageByteArray] data
     * @param imageByteArray File data
     * @throws FileFormatError
     * @throws FileIOError
     * @throws SError
     * @return New file name
     */
    context(error: Raise<SError>)
    fun upsertUserAvatarFile(imageByteArray: ByteArray): Uuid

    /**
     * Get avatar file from [UserEntity.avatarId]
     * @param fileId Name of avatar file
     * @throws FileNotFound
     * @return Avatar file if exists
     */
    context(error: Raise<FileNotFound>)
    fun getUserAvatarFile(fileId: Uuid): File

    /**
     * Delete avatar file [fileId]
     * @param fileId File name to delete
     * @throws FileIOError
     * @throws SError
     * @return Unit if successfully deleted
     */
    context(error: Raise<SError>)
    fun deleteUserAvatarFile(fileId: Uuid)
}