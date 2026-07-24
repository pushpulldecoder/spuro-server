package sh.recompile.spuro.repository.fileRepository

import arrow.core.Either
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.sError.SError
import java.io.File
import kotlin.uuid.Uuid


interface IFilesRepository {

    /**
     * Saves a new file with [imageByteArray] data
     *
     * @param imageByteArray File data
     *
     * @throws FileFormatError
     * @throws FileIOError
     * @throws SError
     *
     * @return [FileFormatError] | [FileIOError] | [SError] || [Uuid] New file name
     */
    fun upsertUserAvatarFile(imageByteArray: ByteArray): Either<SError, Uuid>

    /**
     * Get avatar file from [UserEntity.avatarId]
     *
     * @param fileId Name of avatar file
     *
     * @throws FileNotFound
     *
     * @return [FileNotFound] || [File] Avatar file if exists
     */
    fun getUserAvatarFile(fileId: Uuid): Either<FileNotFound, File>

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
    fun deleteUserAvatarFile(fileId: Uuid): Either<SError, Unit>
}