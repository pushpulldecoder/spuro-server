package sh.recompile.spuro.repository.fileRepository

import arrow.core.raise.context.Raise
import arrow.core.raise.either
import com.sksamuel.scrimage.ImmutableImage
import com.sksamuel.scrimage.nio.JpegWriter
import com.sksamuel.scrimage.nio.PngWriter
import de.stefan_oltmann.kim.Kim
import de.stefan_oltmann.kim.model.MediaFormat
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.extensions.sError.isLeft2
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


    context(error: Raise<SError>)
    override fun upsertUserAvatarFile(imageByteArray: ByteArray): Uuid {
        val metadata = Kim.readMetadata(bytes = imageByteArray)
        try {
            return when (metadata?.mediaFormat) {
                MediaFormat.PNG -> {
                    val newAvatarId = Uuid.random()

                    val image = ImmutableImage.loader().fromBytes(imageByteArray)
                    val avatarFile = File(avatarDir, newAvatarId.toString())
                    image.output(PngWriter.NoCompression, avatarFile)

                    newAvatarId
                }

                MediaFormat.JPEG -> {
                    val newAvatarId = Uuid.random()

                    val image = ImmutableImage.loader().fromBytes(imageByteArray)
                    val avatarFile = File(avatarDir, newAvatarId.toString())
                    image.output(JpegWriter.Default, avatarFile)

                    newAvatarId
                }

                else -> error.raise(FileFormatError(message = "Unknown file format", exception = null))
            }
        } catch (e: IOException) {
            error.raise(FileIOError(message = "Unable to save image file. Unknown error", exception = e))
        } catch (e: Exception) {
            error.raise(SError(message = "Unable to save image file. Unknown error", exception = e))
        }
    }

    context(error: Raise<FileNotFound>)
    override fun getUserAvatarFile(fileId: Uuid): File {
        val avatarFile = File(avatarDir, fileId.toString())
        if (avatarFile.exists()) return avatarFile
        else error.raise(FileNotFound)
    }

    context(error: Raise<SError>)
    override fun deleteUserAvatarFile(fileId: Uuid) {
        try {
            val avatarFile = either { getUserAvatarFile(fileId) }
            if (avatarFile.isLeft2()) return
            avatarFile.value.delete()
        } catch (e: IOException) {
            error.raise(FileIOError(message = "Unable to delete $fileId file", exception = e))
        } catch (e: Exception) {
            error.raise(SError(message = "Unable to delete $fileId file. Unknown error", exception = e))
        }
    }
}
