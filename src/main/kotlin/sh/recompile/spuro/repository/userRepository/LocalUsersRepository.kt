package sh.recompile.spuro.repository.userRepository

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.postgresql.util.PSQLException
import sh.recompile.spuro.database.factory.DatabaseFactory.Companion.dbTransactionBlocking
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.database.model.UsersTable
import sh.recompile.spuro.extensions.Alice
import sh.recompile.spuro.extensions.Alice.calculateHash
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Inject
class LocalUsersRepository(private val database: Database) : IUsersRepository {
    private val logger = noCoLogger<LocalUsersRepository>()

    override fun putUser(username: String, email: String, password: String): UserEntity {
        return try {
            dbTransactionBlocking(db = database) {
                UserEntity.new {
                    this.username = username
                    this.email = email
                    this.passwordHash = password.calculateHash()
                }
            }
        } catch (e: ExposedSQLException) {
            logger.error(e)
            val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
            when (constraint) {
                "spuro_users__unique__username" -> throw UserNameAlreadyExistsException(username)
                "spuro_users__unique__email" -> throw UserEmailAlreadyExistsException(email)
                else -> throw UserRepositoryException("Failed to create user")
            }
        } catch (e: Exception) {
            logger.error(e)
            throw UserRepositoryException("Failed to create user. Unknown error.")
        }
    }

    override fun getUser(id: Uuid): UserEntity? {
        return try {
            dbTransactionBlocking(db = database, readOnly = true) {
                val user = UserEntity.find { UsersTable.id eq id }.singleOrNull()
                return@dbTransactionBlocking user
            }
        } catch (e: ExposedSQLException) {
            logger.error(e)
            throw UserRepositoryException("Failed to get user.")
        } catch (e: Exception) {
            logger.error(e)
            throw UserRepositoryException("Failed to get user. Unknown error.")
        }
    }

    override fun getUser(email: String): UserEntity? {
        return try {
            dbTransactionBlocking(db = database, readOnly = true) {
                val user = UserEntity.find { UsersTable.email eq email }.singleOrNull()
                return@dbTransactionBlocking user
            }
        } catch (e: ExposedSQLException) {
            logger.error(e)
            throw UserRepositoryException("Failed to get user.")
        } catch (e: Exception) {
            logger.error(e)
            throw UserRepositoryException("Failed to get user. Unknown error.")
        }
    }

    override fun validateAndGetUser(email: String, password: String): UserEntity? {
        return try {
            dbTransactionBlocking(db = database, readOnly = true) {
                val user = UserEntity.find { UsersTable.email eq email }.singleOrNull()

                if (user == null) return@dbTransactionBlocking null

                val isUserValidated = Alice.validateHash(plainText = password, goodHash = user.passwordHash)
                if (isUserValidated) return@dbTransactionBlocking user
                else return@dbTransactionBlocking null
            }
        } catch (e: ExposedSQLException) {
            logger.error(e)
            throw UserRepositoryException("Failed to get user.")
        } catch (e: Exception) {
            logger.error(e)
            throw UserRepositoryException("Failed to get user. Unknown error.")
        }
    }

    override fun putOrUpdateUserAvatar(userId: Uuid, avatarId: Uuid): UserEntity {
        return try {
            dbTransactionBlocking(db = database) {
                val user = UserEntity.find { UsersTable.id eq userId }.singleOrNull()
                if (user == null) throw Exception("Unknown error")
                else {
                    user.avatarId = avatarId
                    user
                }
            }
        } catch (e: ExposedSQLException) {
            logger.error(e)
            throw UserRepositoryException("Failed to put user")
        } catch (e: Exception) {
            logger.error(e)
            throw UserRepositoryException("Failed to put user. Unknown error.")
        }
    }
}