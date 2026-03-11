package sh.recompile.spuro.dataStructure.repository.fileManager

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import sh.recompile.spuro.application.AppConfig
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
abstract class FileManager : KoinComponent {
    protected val appConfig by inject<AppConfig>()

    abstract fun createDataDirectories()

    abstract fun putUserProfilePicture(imageByteArray: ByteArray): Uuid?
    abstract fun getUserProfilePicture(uuid: Uuid): File?
    abstract fun deleteUserProfilePicture(avatarId: Uuid): Boolean
}
