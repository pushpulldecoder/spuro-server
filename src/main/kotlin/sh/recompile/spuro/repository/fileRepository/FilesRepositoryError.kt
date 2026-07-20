package sh.recompile.spuro.repository.fileRepository

import sh.recompile.spuro.extensions.sError.SError


data class FileIOError(override val message: String?, override val exception: Exception?) : SError()

data class FileFormatError(override val message: String?, override val exception: Exception?) : SError()

data object FileNotFound : SError()