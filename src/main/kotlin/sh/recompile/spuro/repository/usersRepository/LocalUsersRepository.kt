package sh.recompile.spuro.repository.usersRepository

import arrow.core.Either
import arrow.core.left
import arrow.core.right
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
import sh.recompile.spuro.extensions.sError.SError
import kotlin.uuid.Uuid


@Inject
class LocalUsersRepository(private val database: Database) : IUsersRepository {
    private val logger = noCoLogger<LocalUsersRepository>()

    override fun putUser(username: String, email: String, password: String): Either<SError, Unit> = try {
        dbTransactionBlocking(db = database) {
//            Why not UsersEntity.new?
//            UsersEntity.new is batch operation. Will need to check constraint restriction from BatchUpdateException instead of PSQLException, just extra steps
            UsersTable.insert {
                it[this.username] = username
                it[this.email] = email
                it[this.passwordHash] = password.calculateHash()
            }
            Unit.right()
        }
    } catch (e: ExposedSQLException) {
        val constraint = (e.cause as? PSQLException)?.serverErrorMessage?.constraint
        when (constraint) {
            "spuro_users__unique__username" -> UsernameConflictError.left()
            "spuro_users__unique__email" -> UserEmailConflictError.left()
            else -> ExposedSQLError(message = "Failed to create user", exception = e).left()
        }
    } catch (e: Exception) {
        logger.error(e)
        SError(message = "Failed to create user. Unknown error.", exception = e).left()
    }

    override fun getUser(id: Uuid): Either<SError, UserEntity> = try {
        dbTransactionBlocking(db = database, readOnly = true) {
            val userEntity = UserEntity.find { UsersTable.id eq id }.singleOrNull()

            return@dbTransactionBlocking userEntity?.right() ?: UserNotFoundError(message = "User $id not found").left()
        }
    } catch (e: Exception) {
        logger.error(e)
        SError(message = "Failed to get user. Unknown error.", exception = e).left()
    }

    override fun getUser(email: String): Either<SError, UserEntity> = try {
        dbTransactionBlocking(db = database, readOnly = true) {
            val userEntity = UserEntity.find { UsersTable.email eq email }.singleOrNull()

            return@dbTransactionBlocking userEntity?.right() ?: UserNotFoundError(message = "User $email not found").left()
        }
    } catch (e: Exception) {
        logger.error(e)
        SError(message = "Failed to get user. Unknown error.", exception = e).left()
    }

    override fun patchUserAvatar(userId: Uuid, avatarId: Uuid): Either<SError, UserEntity> = try {
        dbTransactionBlocking(db = database) {
            val userEntity = UserEntity.find { UsersTable.id eq userId }.singleOrNull()

            if (userEntity == null) return@dbTransactionBlocking UserNotFoundError(message = "User $userId not found").left()

            userEntity.avatarId = avatarId
            return@dbTransactionBlocking userEntity.right()
        }
    } catch (e: Exception) {
        logger.error(e)
        SError(message = "Failed to patch user. Unknown error.", exception = e).left()
    }

    override fun validateAndGetUser(email: String, password: String): Either<SError, UserEntity> = try {
        dbTransactionBlocking(db = database, readOnly = true) {
            val userEntity = UserEntity.find { UsersTable.email eq email }.singleOrNull()

            if (userEntity == null) return@dbTransactionBlocking UserNotFoundError(message = "User $email not found").left()

            val isPasswordValidated = Alice.validateHash(plainText = password, goodHash = userEntity.passwordHash)
            if (isPasswordValidated) return@dbTransactionBlocking InvalidUserCredentials.left()

            return@dbTransactionBlocking userEntity.right()
        }
    } catch (e: Exception) {
        logger.error(e)
        SError(message = "Failed to validate user. Unknown error.", exception = e).left()
    }
}