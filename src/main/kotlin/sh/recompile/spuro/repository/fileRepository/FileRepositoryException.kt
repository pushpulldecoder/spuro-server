package sh.recompile.spuro.repository.fileRepository


sealed class FileRepositoryException(override val message: String) : RuntimeException() {}

class UnknownFileTypeException(override val message: String) : FileRepositoryException(message)
