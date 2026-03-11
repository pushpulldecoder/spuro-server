package sh.recompile.spuro.dataStructure.repository.fileManager

import io.klogging.noCoLogger
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
class SimpleFileManager : FileManager() {
    val logger = noCoLogger<SimpleFileManager>()

    private val dataDir = File(appConfig.dataPath)
    lateinit var avatarDir: File

    override fun createDataDirectories() {
        avatarDir = File(dataDir, "avatar")
        if (avatarDir.mkdirs()) logger.debug("Created avatar directory")
    }

    override fun putUserProfilePicture(imageByteArray: ByteArray): Uuid? {
        TODO()
//        try {
//            val metadata = Kim.readMetadata(bytes = imageByteArray)
//            when (metadata?.imageFormat) {
//                ImageFormat.JPEG -> {
//                    val newAvatarId = Uuid.random()
//                    val image = ImmutableImage
//                        .loader()
//                        .fromBytes(imageByteArray)
//                    val avatarFile = File(avatarDir, newAvatarId.toString())
//
////                    todo  Compress image to reasonable size or enforce max size limit
//                    image.output(JpegWriter.Default, avatarFile)
//
//                    return newAvatarId
//                }
//
//                ImageFormat.PNG -> {
//                }
//            }
//        } catch (e: Exception) {
//
//            return null
//        }
    }

    override fun getUserProfilePicture(uuid: Uuid): File? {
        TODO("Not yet implemented")
    }

    override fun deleteUserProfilePicture(avatarId: Uuid): Boolean {
        TODO("Not yet implemented")
    }
}
