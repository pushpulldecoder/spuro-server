package sh.recompile.spuro.repository.fileRepository

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.right
import com.sksamuel.scrimage.ImmutableImage
import com.sksamuel.scrimage.nio.JpegWriter
import com.sksamuel.scrimage.nio.PngWriter
import de.stefan_oltmann.kim.Kim
import de.stefan_oltmann.kim.model.MediaFormat
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.extensions.sError.SError
import java.io.File
import java.io.IOException
import kotlin.uuid.Uuid


@Inject
class LocalFilesRepository(private val appConfig: AppConfig) : IFilesRepository {

    val logger = noCoLogger<LocalFilesRepository>()

    private val dataDir = File(appConfig.dataPath)
    lateinit var avatarDir: File

    private fun createDataDirectories() {
        avatarDir = File(dataDir, "avatar")
        if (avatarDir.mkdirs()) logger.debug("Created avatar directory")
    }

    init {
        createDataDirectories()
    }

    override fun upsertUserAvatarFile(imageByteArray: ByteArray): Either<SError, Uuid> {
        val metadata = Kim.readMetadata(bytes = imageByteArray)
        return try {
            when (metadata?.mediaFormat) {
                MediaFormat.PNG -> {
                    val newAvatarId = Uuid.random()

                    val image = ImmutableImage.loader().fromBytes(imageByteArray)
                    val avatarFile = File(avatarDir, newAvatarId.toString())
                    image.output(PngWriter.NoCompression, avatarFile)

                    newAvatarId.right()
                }

                MediaFormat.JPEG -> {
                    val newAvatarId = Uuid.random()

                    val image = ImmutableImage.loader().fromBytes(imageByteArray)
                    val avatarFile = File(avatarDir, newAvatarId.toString())
                    image.output(JpegWriter.Default, avatarFile)

                    newAvatarId.right()
                }

                else -> FileFormatError(message = "Unknown file format", exception = null).left()
            }
        } catch (e: IOException) {
            FileIOError(message = "Unable to save image file. Unknown error", exception = e).left()
        } catch (e: Exception) {
            SError(message = "Unable to save image file. Unknown error", exception = e).left()
        }
    }

    override fun getUserAvatarFile(fileId: Uuid): Either<FileNotFound, File> {
        val avatarFile = File(avatarDir, fileId.toString())
        return if (avatarFile.exists()) avatarFile.right()
        else FileNotFound.left()
    }

    override fun deleteUserAvatarFile(fileId: Uuid): Either<SError, Unit> = either {
        val avatarFile = getUserAvatarFile(fileId)
        try {
            avatarFile.onRight { it.delete() }
        } catch (e: IOException) {
            raise(FileIOError(message = "Unable to delete $fileId file", exception = e))
        } catch (e: Exception) {
            raise(SError(message = "Unable to delete $fileId file. Unknown error", exception = e))
        }
    }
}
