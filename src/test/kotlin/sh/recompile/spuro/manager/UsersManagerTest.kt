package sh.recompile.sh.recompile.spuro.manager

import arrow.core.raise.context.Raise
import arrow.core.raise.context.either
import arrow.core.raise.context.raise
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.Alice.calculateHash
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.fileRepository.FileIOError
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.fileRepository.LocalFilesRepository
import sh.recompile.spuro.repository.usersRepository.*
import kotlin.uuid.Uuid


class UsersManagerTest {

    val usersRepositoryMock: IUsersRepository = mockk<LocalUsersRepository>()
    val filesRepositoryMock: IFilesRepository = mockk<LocalFilesRepository>()
    val usersManager = UsersManager(usersRepositoryMock, filesRepositoryMock)

    val userEntityId1 = Uuid.parse("00000000000000000000000000000001")
    val userEntityId2 = Uuid.parse("00000000000000000000000000000002")

    val avatarId1 = Uuid.parse("00000000000000000000000001000001")
    val avatarId2 = Uuid.parse("00000000000000000000000001000002")
    val avatarId3 = Uuid.parse("00000000000000000000000001000003")
    val avatarId4 = Uuid.parse("00000000000000000000000001000004")

    val password1 = "password_1"
    val password2 = "password_2"
    val passwordHash1 = "password_1".calculateHash()
    val passwordHash2 = "password_2".calculateHash()

    fun initUserEntity1(): UserEntity {
        val userEntity = mockk<UserEntity>()
        every { userEntity.id.value.toHexString() } returns userEntityId1.toHexString()
        every { userEntity.username } returns "user_1"
        every { userEntity.email } returns "user_1@email.com"
        every { userEntity.passwordHash } returns passwordHash1
        every { userEntity.avatarId } returns avatarId1

        return userEntity
    }

    fun initUserEntity2(): UserEntity {
        val userEntity = mockk<UserEntity>()
        every { userEntity.id.value.toHexString() } returns userEntityId2.toHexString()
        every { userEntity.username } returns "user_2"
        every { userEntity.email } returns "user_2@email.com"
        every { userEntity.passwordHash } returns passwordHash2
        every { userEntity.avatarId } returns avatarId2

        return userEntity
    }


    @Test
    @DisplayName("Put user successfully test")
    fun putUser_1_test() {
        every { context(any<Raise<SError>>()) { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } } returns Unit

        val result = either {
            usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")
        }

        assert(result.isRight { it == Unit })
    }

    @Test
    @DisplayName("Put user username already exists")
    fun putUser_2_test() {
        val result = either {
            every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } answers { raise(UsernameConflictError) }

            usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")
        }

        assert(result.isLeft())
        assert(result.isLeft { it == UsernameConflictError })
    }

    @Test
    @DisplayName("Put user email already exists")
    fun putUser_3_test() {
        val result = either {
            every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } answers { raise(UserEmailConflictError) }

            usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")
        }

        assert(result.isLeft())
        assert(result.isLeft { it == UserEmailConflictError })
    }

    @Test
    @DisplayName("Put user throws ExposedSQLException exception")
    fun putUser_4_test() {
        val exception1 = mockk<ExposedSQLException>()

        val result = either {
            every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } answers { raise(ExposedSQLError(message = "Failed to create user", exception = exception1)) }

            usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")
        }

        assert(result.isLeft())
        assert(result.isLeft { it == ExposedSQLError(message = "Failed to create user", exception = exception1) })
    }

    @Test
    @DisplayName("Put user throws unknown exception")
    fun putUser_5_test() {
        val exception1 = mockk<Exception>()

        val result = either {
            every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } answers { raise(SError(message = "Failed to create user", exception = exception1)) }

            usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")
        }

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Failed to create user", exception = exception1) })
    }

    @Test
    @DisplayName("Get user with id exists in database returns UserEntity")
    fun getUser_1_test() {
        val userEntity1 = initUserEntity1()

        val result = either {
            every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1

            usersManager.getUser(userEntityId1)
        }

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId1 })
    }

    @Test
    @DisplayName("Get user with id does not exists in database raises UserNotFoundError")
    fun getUser_2_test() {
        val result = either {
            every { usersRepositoryMock.getUser(userEntityId1) } answers { raise(UserNotFoundError(message = "User $userEntityId1 not found")) }

            usersManager.getUser(userEntityId1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == UserNotFoundError(message = "User $userEntityId1 not found") })
    }

    @Test
    @DisplayName("Get user with id  raises SError")
    fun getUser_3_test() {
        val exception1 = Exception("Exception")
        val result = either {
            every { usersRepositoryMock.getUser(userEntityId1) } answers { raise(SError(message = "Unknown error", exception = exception1)) }

            usersManager.getUser(userEntityId1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown error", exception = exception1) })
    }

    @Test
    @DisplayName("Get user with email exists in database returns UserEntity")
    fun getUser_4_test() {
        val userEntity1 = initUserEntity1()

        val result = either {
            every { usersRepositoryMock.getUser("user_1@email.com") } returns userEntity1

            usersManager.getUser("user_1@email.com")
        }

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId1 })
    }

    //
    @Test
    @DisplayName("Get user with id does not exists in database raises UserNotFoundError")
    fun getUser_5_test() {
        val result = either {
            every { usersRepositoryMock.getUser("user_1@email.com") } answers { raise(UserNotFoundError(message = "User user_1@email.com not found")) }

            usersManager.getUser("user_1@email.com")
        }

        assert(result.isLeft())
        assert(result.isLeft { it == UserNotFoundError(message = "User user_1@email.com not found") })
    }

    @Test
    @DisplayName("Get user with id throws exception raises GetUserError.UnknownError")
    fun getUser_6_test() {
        val exception1 = Exception("Exception")
        val result = either {
            every { usersRepositoryMock.getUser("user_1@email.com") } answers { raise(SError(message = "Unknown error", exception = exception1)) }

            usersManager.getUser("user_1@email.com")
        }

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown error", exception = exception1) })
    }

    @Test
    @DisplayName("Successfully validate user")
    fun validateAndGetUser_1_test() {
        val userEntity1 = initUserEntity1()

        val result = either {
            every { usersRepositoryMock.validateAndGetUser(email = "user_1@email.com", password = password1) } returns userEntity1

            usersManager.validateAndGetUser(email = "user_1@email.com", password = password1)
        }

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId1 })
    }

    @Test
    @DisplayName("validateAndGetUser raises UserNotFoundError as user does not exists")
    fun validateAndGetUser_2_test() {
        val result = either {
            every { usersRepositoryMock.validateAndGetUser(email = "user_3@email.com", password = password1) } answers { raise(UserNotFoundError("User user_3@email.com not found")) }

            usersManager.validateAndGetUser(email = "user_3@email.com", password = password1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == UserNotFoundError("User user_3@email.com not found") })
    }

    @Test
    @DisplayName("validateAndGetUser raises InvalidUserCredentials as email and password does not match")
    fun validateAndGetUser_3_test() {
        val result = either {
            every { usersRepositoryMock.validateAndGetUser(email = "user_3@email.com", password = password1) } answers { raise(InvalidUserCredentials) }

            usersManager.validateAndGetUser(email = "user_3@email.com", password = password1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == InvalidUserCredentials })
    }

    @Test
    @DisplayName("validateAndGetUser raises InvalidUserCredentials as email and password does not match")
    fun validateAndGetUser_4_test() {
        val exception1 = Exception("Exception")

        val result = either {
            every { usersRepositoryMock.validateAndGetUser(email = "user_3@email.com", password = password1) } answers { raise(SError(message = "Unknown error", exception = exception1)) }

            usersManager.validateAndGetUser(email = "user_3@email.com", password = password1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown error", exception = exception1) })
    }

    @Test
    @DisplayName("Successfully update user avatar")
    fun updateUserAvatar_1_test() {
        val userEntity1 = initUserEntity1()

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        val byteArray1 = ByteArray(16)

        every { context(any<Raise<SError>>()) { usersRepositoryMock.getUser(userEntityId1) } } returns userEntity1
        every { context(any<Raise<SError>>()) { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } } returns Unit
        every { context(any<Raise<SError>>()) { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } } returns avatarId3
        every { context(any<Raise<SError>>()) { usersRepositoryMock.patchUserAvatar(userEntityId1, avatarId3) } } returns userEntity1Updated

        val result = either {
            usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)
        }

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId3 })
    }

    @Test
    @DisplayName("UserNotFoundError while updateUserAvatar raise SError")
    fun updateUserAvatar_2_test() {
        val userEntity1 = initUserEntity1()

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        val byteArray1 = ByteArray(16)

        mockkConstructor(Raise::class)


        val result = either {
            usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)
        }

        assert(result.isLeft())
        println(result.leftOrNull())
        assert(result.isLeft { it == SError(message = "Invalid credentials") })
    }

    @Test
    @DisplayName("SError while updateUserAvatar raise SError")
    fun updateUserAvatar_3_test() {
        val userEntity1 = initUserEntity1()

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        val byteArray1 = ByteArray(16)

        every { context(any<Raise<SError>>()) { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } } returns Unit
        every { context(any<Raise<SError>>()) { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } } returns avatarId3
        every { context(any<Raise<SError>>()) { usersRepositoryMock.patchUserAvatar(userEntityId1, avatarId3) } } returns userEntity1Updated

        val result = either {
            every { context(any<Raise<SError>>()) { usersRepositoryMock.getUser(userEntityId1) } } answers { raise(SError(message = "Invalid credentials")) }
            usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Invalid credentials") })
    }


    @Test
    @DisplayName("Successfully delete avatar file")
    fun deleteAvatarFile_1_test() {
        val result = either {
            every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns Unit

            usersManager.deleteAvatarFile(avatarId1)
        }

        assert(result.isRight())
    }

    @Test
    @DisplayName("Deleting avatar file raises FileIOError")
    fun deleteAvatarFile_2_test() {
        val exception1 = Exception("Exception 1")

        val result = either {
            every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } answers { raise(FileIOError(message = "Unable to delete $avatarId1 file", exception = exception1)) }

            usersManager.deleteAvatarFile(avatarId1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == FileIOError(message = "Unable to delete $avatarId1 file", exception = exception1) })
    }

    @Test
    @DisplayName("Deleting avatar file raises SError")
    fun deleteAvatarFile_3_test() {
        val exception1 = Exception("Exception 1")

        val result = either {
            every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } answers { raise(SError(message = "Unable to delete $avatarId1 file", exception = exception1)) }

            usersManager.deleteAvatarFile(avatarId1)
        }

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unable to delete $avatarId1 file", exception = exception1) })
    }
}
