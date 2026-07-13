package sh.recompile.spuro.repository.fileRepository.filesRepositoryError



sealed class UpsertAvatarError {
    data class UnknownError(val message: String = "Unknown error", val exception: Exception? = null) : UpsertAvatarError()

    data object FileTypeError : UpsertAvatarError() {
        val message: String = "Unknown image format. Upload jpeg or png file"
    }
}
