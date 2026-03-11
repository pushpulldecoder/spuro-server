package sh.recompile.spuro.repository.fileRepository

import com.ashampoo.kim.Kim
import com.ashampoo.kim.model.ImageFormat
import com.sksamuel.scrimage.ImmutableImage
import com.sksamuel.scrimage.nio.JpegWriter
import com.sksamuel.scrimage.nio.PngWriter
import io.klogging.noCoLogger
import sh.recompile.spuro.application.AppConfig
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class LocalFileRepository(private val appConfig: AppConfig) : IFileRepository {

    val logger = noCoLogger<LocalFileRepository>()

    private val dataDir = File(appConfig.dataPath)
    lateinit var avatarDir: File

    private fun createDataDirectories() {
        avatarDir = File(dataDir, "avatar")
        if (avatarDir.mkdirs()) logger.debug("Created avatar directory")
    }

    init {
        createDataDirectories()
    }


    override fun putOrUpdateUserAvatarFile(userId: Uuid, imageByteArray: ByteArray): Uuid {
        val metadata = Kim.readMetadata(bytes = imageByteArray)
        when (metadata?.imageFormat) {
            ImageFormat.PNG -> {
                val newAvatarId = Uuid.random()

                val image = ImmutableImage.loader().fromBytes(imageByteArray)
                val avatarFile = File(avatarDir, newAvatarId.toString())
                image.output(PngWriter.NoCompression, avatarFile)

                return newAvatarId
            }

            ImageFormat.JPEG -> {
                val newAvatarId = Uuid.random()

                val image = ImmutableImage.loader().fromBytes(imageByteArray)
                val avatarFile = File(avatarDir, newAvatarId.toString())
                image.output(JpegWriter.Default, avatarFile)

                return newAvatarId

            }

            else -> throw UnknownFileTypeException("Unknown image format. Upload jpeg or png file")
        }
    }

    override fun getUserAvatarFile(fileId: Uuid): File? {
        val avatarFile = File(avatarDir, fileId.toString())
        return if (avatarFile.exists()) avatarFile
        else null
    }

    override fun deleteUserAvatarFile(fileId: Uuid): Boolean {
        return getUserAvatarFile(fileId)?.delete() ?: true
    }
}
