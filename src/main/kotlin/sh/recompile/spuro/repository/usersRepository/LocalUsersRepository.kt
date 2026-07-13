package sh.recompile.spuro.repository.usersRepository

import arrow.core.raise.Raise
import arrow.core.raise.context.ensure
import arrow.core.raise.context.ensureNotNull
import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.postgresql.util.PSQLException
import sh.recompile.spuro.database.factory.DatabaseFactory.Companion.dbTransactionBlocking
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.database.model.UsersTable
import sh.recompile.spuro.extensions.Alice
import sh.recompile.spuro.extensions.Alice.calculateHash
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.GetUserError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.UserAuthError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PatchUserError
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PutUserError
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Inject
class LocalUsersRepository(private val database: Database) : IUsersRepository {
    private val logger = noCoLogger<LocalUsersRepository>()

    context(error: Raise<PutUserError>)
    override fun putUser(username: String, email: String, password: String) = try {
        dbTransactionBlocking(db = database) {
//            Why not UsersEntity.new?
//            UsersEntity.new is batch operation. Will need to check constraint restriction from BatchUpdateException instead of PSQLException, just extra steps
            UsersTable.insert {
                it[this.username] = username
                it[this.email] = email
                it[this.passwordHash] = password.calculateHash()
            }
            Unit
        }
    } catch (e: ExposedSQLException) {
        val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
        when (constraint) {
            "spuro_users__unique__username" -> error.raise(PutUserError.NameAlreadyExists(username))
            "spuro_users__unique__email" -> error.raise(PutUserError.EmailAlreadyExists(email))
            else -> error.raise(PutUserError.UnknownError(message = "Failed to create user", exception = e))
        }
    } catch (e: Exception) {
        logger.error(e)
        error.raise(PutUserError.UnknownError(message = "Failed to create user. Unknown error.", exception = e))
    }

    context(error: Raise<GetUserError>)
    override fun getUser(id: Uuid): UserEntity = try {
        dbTransactionBlocking(db = database, readOnly = true) {
            val userEntity = UserEntity.find { UsersTable.id eq id }.singleOrNull()
            ensureNotNull(userEntity) { error.raise(GetUserError.UserNotFound) }

            userEntity
        }
    } catch (e: Exception) {
        logger.error(e)
        error.raise(GetUserError.UnknownError(exception = e))
    }

    context(error: Raise<GetUserError>)
    override fun getUser(email: String): UserEntity = try {
        dbTransactionBlocking(db = database, readOnly = true) {
            val userEntity = UserEntity.find { UsersTable.email eq email }.singleOrNull()
            ensureNotNull(userEntity) { error.raise(GetUserError.UserNotFound) }

            userEntity
        }
    } catch (e: Exception) {
        logger.error(e)
        error.raise(GetUserError.UnknownError(exception = e))
    }

    context(error: Raise<UserAuthError>)
    override fun validateAndGetUser(email: String, password: String): UserEntity = try {
        dbTransactionBlocking(db = database, readOnly = true) {
            val userEntity = UserEntity.find { UsersTable.email eq email }.singleOrNull()
            ensureNotNull(userEntity) { error.raise(UserAuthError.UserNotFound) }

            val isPasswordValidated = Alice.validateHash(plainText = password, goodHash = userEntity.passwordHash)
            ensure(isPasswordValidated) { error.raise(UserAuthError.InvalidUserCredentials) }

            return@dbTransactionBlocking userEntity
        }
    } catch (e: Exception) {
        logger.error(e)
        error.raise(UserAuthError.UnknownError(exception = e))
    }

    context(error: Raise<PatchUserError>)
    override fun patchUserAvatar(userId: Uuid, avatarId: Uuid): UserEntity = try {
        dbTransactionBlocking(db = database) {
            val userEntity = UserEntity.find { UsersTable.id eq userId }.singleOrNull()
            ensureNotNull(userEntity) { error.raise(PatchUserError.UserNotFound) }
            
            userEntity.avatarId = avatarId
            userEntity
        }
    } catch (e: Exception) {
        logger.error(e)
        error.raise(PatchUserError.UnknownError(exception = e))
    }
}