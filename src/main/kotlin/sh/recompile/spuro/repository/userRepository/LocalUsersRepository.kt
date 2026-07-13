package sh.recompile.spuro.repository.userRepository

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.postgresql.util.PSQLException
import sh.recompile.spuro.database.factory.DatabaseFactory.Companion.dbTransactionBlocking
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.database.model.UserModel
import sh.recompile.spuro.database.model.UsersTable
import sh.recompile.spuro.extensions.Alice
import sh.recompile.spuro.extensions.Alice.calculateHash
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class LocalUsersRepository(private val database: Database) : IUsersRepository {
    private val logger = noCoLogger<LocalUsersRepository>()

    override fun putUser(username: String, email: String, password: String): UserModel {
        return try {
            dbTransactionBlocking(db = database) {
                val userEntity = UserEntity.new {
                    this.username = username
                    this.email = email
                    this.passwordHash = password.calculateHash()
                }
                UserModel.fromEntity(userEntity)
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

    override fun getUser(id: Uuid): UserModel? {
        return try {
            dbTransactionBlocking(db = database, readOnly = true) {
                val user = UserEntity
                    .find { UsersTable.id eq id }
                    .map { UserModel.fromEntity(it) }
                    .singleOrNull()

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

    override fun getUser(email: String): UserModel? {
        return try {
            dbTransactionBlocking(db = database, readOnly = true) {
                val user = UserEntity
                    .find { UsersTable.email eq email }
                    .map { UserModel.fromEntity(it) }
                    .singleOrNull()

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

    override fun validateAndGetUser(email: String, password: String): UserModel? {
        return try {
            dbTransactionBlocking(db = database, readOnly = true) {
                val userModel = UserEntity
                    .find { UsersTable.email eq email }
                    .map { UserModel.fromEntity(it) }
                    .singleOrNull()

                if (userModel == null) return@dbTransactionBlocking null

                val isUserValidated = Alice.validateHash(plainText = password, goodHash = userModel.passwordHash)
                if (isUserValidated) return@dbTransactionBlocking userModel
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

    override fun putOrUpdateUserAvatar(userId: Uuid, avatarId: Uuid): UserModel {
        return try {
            dbTransactionBlocking(db = database) {
                val userEntity = UserEntity
                    .find { UsersTable.id eq userId }
                    .firstOrNull()
                if (userEntity == null) throw Exception("Unknown error")
                else {
                    userEntity.avatarId = avatarId
                    UserModel.fromEntity(userEntity)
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