package sh.recompile.sh.recompile.spuro.manager

import arrow.core.left
import arrow.core.right
import io.mockk.every
import io.mockk.mockk
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.extensions.Alice.calculateHash
import sh.recompile.spuro.extensions.sError.SError
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.fileRepository.FileFormatError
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
        every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } returns Unit.right()


        val result = usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")

        assert(result.isRight { it == Unit })
    }

    @Test
    @DisplayName("Put user username already exists")
    fun putUser_2_test() {

        every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } returns UsernameConflictError.left()

        val result = usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")

        assert(result.isLeft())
        assert(result.isLeft { it == UsernameConflictError })
    }

    @Test
    @DisplayName("Put user email already exists")
    fun putUser_3_test() {
        every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } returns UserEmailConflictError.left()

        val result = usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")

        assert(result.isLeft())
        assert(result.isLeft { it == UserEmailConflictError })
    }

    @Test
    @DisplayName("Put user throws ExposedSQLException exception")
    fun putUser_4_test() {
        val exception1 = mockk<ExposedSQLException>()

        every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } returns ExposedSQLError(message = "Failed to create user", exception = exception1).left()

        val result = usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")

        assert(result.isLeft())
        assert(result.isLeft { it == ExposedSQLError(message = "Failed to create user", exception = exception1) })
    }

    @Test
    @DisplayName("Put user throws unknown exception")
    fun putUser_5_test() {
        val exception1 = mockk<Exception>()

        every { usersRepositoryMock.putUser(username = "user_1", email = "user_1@email.com", password = "password_1") } returns SError(message = "Failed to create user", exception = exception1).left()

        val result = usersManager.putUser(username = "user_1", email = "user_1@email.com", password = "password_1")

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Failed to create user", exception = exception1) })
    }

    @Test
    @DisplayName("Get user with id exists in database returns UserEntity")
    fun getUser_1_test() {
        val userEntity1 = initUserEntity1()

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()

        val result = usersManager.getUser(userEntityId1)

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
        every { usersRepositoryMock.getUser(userEntityId1) } returns UserNotFoundError(message = "User $userEntityId1 not found").left()

        val result = usersManager.getUser(userEntityId1)

        assert(result.isLeft())
        assert(result.isLeft { it == UserNotFoundError(message = "User $userEntityId1 not found") })
    }

    @Test
    @DisplayName("Get user with id  raises SError")
    fun getUser_3_test() {
        val exception1 = Exception("Exception")

        every { usersRepositoryMock.getUser(userEntityId1) } returns SError(message = "Unknown error", exception = exception1).left()

        val result = usersManager.getUser(userEntityId1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown error", exception = exception1) })
    }

    @Test
    @DisplayName("Get user with email exists in database returns UserEntity")
    fun getUser_4_test() {
        val userEntity1 = initUserEntity1()

        every { usersRepositoryMock.getUser("user_1@email.com") } returns userEntity1.right()

        val result = usersManager.getUser("user_1@email.com")

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId1 })
    }

    @Test
    @DisplayName("Get user with id does not exists in database raises UserNotFoundError")
    fun getUser_5_test() {
        every { usersRepositoryMock.getUser("user_1@email.com") } returns UserNotFoundError(message = "User user_1@email.com not found").left()

        val result = usersManager.getUser("user_1@email.com")

        assert(result.isLeft())
        assert(result.isLeft { it == UserNotFoundError(message = "User user_1@email.com not found") })
    }

    @Test
    @DisplayName("Get user with id throws exception raises GetUserError.UnknownError")
    fun getUser_6_test() {
        val exception1 = Exception("Exception")

        every { usersRepositoryMock.getUser("user_1@email.com") } returns SError(message = "Unknown error", exception = exception1).left()

        val result = usersManager.getUser("user_1@email.com")

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown error", exception = exception1) })
    }

    @Test
    @DisplayName("Successfully validate user")
    fun validateAndGetUser_1_test() {
        val userEntity1 = initUserEntity1()

        every { usersRepositoryMock.validateAndGetUser(email = "user_1@email.com", password = password1) } returns userEntity1.right()

        val result = usersManager.validateAndGetUser(email = "user_1@email.com", password = password1)

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId1 })
    }

    @Test
    @DisplayName("validateAndGetUser returns UserNotFoundError as user does not exists")
    fun validateAndGetUser_2_test() {
        every { usersRepositoryMock.validateAndGetUser(email = "user_3@email.com", password = password1) } returns UserNotFoundError("User user_3@email.com not found").left()

        val result = usersManager.validateAndGetUser(email = "user_3@email.com", password = password1)

        assert(result.isLeft())
        assert(result.isLeft { it == UserNotFoundError("User user_3@email.com not found") })
    }

    @Test
    @DisplayName("validateAndGetUser returns InvalidUserCredentials as email and password does not match")
    fun validateAndGetUser_3_test() {
        every { usersRepositoryMock.validateAndGetUser(email = "user_3@email.com", password = password1) } returns InvalidUserCredentials.left()

        val result = usersManager.validateAndGetUser(email = "user_3@email.com", password = password1)

        assert(result.isLeft())
        assert(result.isLeft { it == InvalidUserCredentials })
    }

    @Test
    @DisplayName("validateAndGetUser returns SError due to unhandled error")
    fun validateAndGetUser_4_test() {
        val exception1 = Exception("Exception")

        every { usersRepositoryMock.validateAndGetUser(email = "user_3@email.com", password = password1) } returns SError(message = "Unknown error", exception = exception1).left()

        val result = usersManager.validateAndGetUser(email = "user_3@email.com", password = password1)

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

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()
        every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns Unit.right()
        every { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } returns avatarId3.right()
        every { usersRepositoryMock.patchUserAvatar(userEntityId1, avatarId3) } returns userEntity1Updated.right()

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isRight())
        assert(result.isRight { it.id.value.toHexString() == userEntityId1.toHexString() })
        assert(result.isRight { it.username == "user_1" })
        assert(result.isRight { it.email == "user_1@email.com" })
        assert(result.isRight { it.passwordHash == passwordHash1 })
        assert(result.isRight { it.avatarId == avatarId3 })
    }

    @Test
    @DisplayName("updateUserAvatar encounters UserNotFoundError and returns SError")
    fun updateUserAvatar_2_test() {
        val userEntity1 = initUserEntity1()

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3
        every { usersRepositoryMock.getUser(userEntityId1) } returns UserNotFoundError(message = "${userEntity1.id} not found").left()

        val byteArray1 = ByteArray(16)

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Invalid credentials") })
    }

    @Test
    @DisplayName("updateUserAvatar encounters SError and returns SError")
    fun updateUserAvatar_3_test() {
        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3
        every { usersRepositoryMock.getUser(userEntityId1) } returns SError(message = "Error 1").left()

        val byteArray1 = ByteArray(16)

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown Error") })
    }

    @Test
    @DisplayName("updateUserAvatar encounters FileFormatError and returns passthrough")
    fun updateUserAvatar_4_test() {
        val userEntity1 = initUserEntity1()
        val byteArray1 = ByteArray(16)
        val exception1 = Exception("Exception 1")

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()
        every { filesRepositoryMock.deleteUserAvatarFile(any()) } returns Unit.right()
        every { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } returns FileFormatError(message = "Error in file format", exception = exception1).left()

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == FileFormatError(message = "Error in file format", exception = exception1) })
    }

    @Test
    @DisplayName("updateUserAvatar encounters FileIOError and returns SError")
    fun updateUserAvatar_5_test() {
        val userEntity1 = initUserEntity1()
        val byteArray1 = ByteArray(16)
        val exception1 = Exception("Exception 1")

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()
        every { filesRepositoryMock.deleteUserAvatarFile(any()) } returns Unit.right()
        every { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } returns FileIOError(message = "Error deleting file", exception = exception1).left()

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Error deleting file", exception = exception1) })
    }

    @Test
    @DisplayName("updateUserAvatar encounters SError and returns passthrough")
    fun updateUserAvatar_6_test() {
        val userEntity1 = initUserEntity1()
        val byteArray1 = ByteArray(16)
        val exception1 = Exception("Exception 1")

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()
        every { filesRepositoryMock.deleteUserAvatarFile(any()) } returns Unit.right()
        every { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } returns SError(message = "Unknown error", exception = exception1).left()

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown error", exception = exception1) })
    }

    @Test
    @DisplayName("updateUserAvatar encounters UserNotFoundError and returns SError")
    fun updateUserAvatar_7_test() {
        val userEntity1 = initUserEntity1()
        val byteArray1 = ByteArray(16)

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()
        every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns Unit.right()
        every { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } returns avatarId3.right()
        every { usersRepositoryMock.patchUserAvatar(userEntityId1, avatarId3) } returns UserNotFoundError().left()

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Invalid credentials") })
    }

    @Test
    @DisplayName("updateUserAvatar encounters UserNotFoundError and returns SError")
    fun updateUserAvatar_8_test() {
        val userEntity1 = initUserEntity1()
        val byteArray1 = ByteArray(16)
        val exception1 = Exception("Exception 1")

        val userEntity1Updated = initUserEntity1()
        every { userEntity1Updated.avatarId } returns avatarId3

        every { usersRepositoryMock.getUser(userEntityId1) } returns userEntity1.right()
        every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns Unit.right()
        every { filesRepositoryMock.upsertUserAvatarFile(byteArray1) } returns avatarId3.right()
        every { usersRepositoryMock.patchUserAvatar(userEntityId1, avatarId3) } returns SError(message = "Unknown error", exception = exception1).left()

        val result = usersManager.updateUserAvatar(userId = userEntityId1, imageByteArray = byteArray1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unknown Error") })
    }

    @Test
    @DisplayName("Successfully delete avatar file")
    fun deleteAvatarFile_1_test() {
        every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns Unit.right()

        val result = usersManager.deleteAvatarFile(fileId = avatarId1)

        assert(result.isRight())
    }

    @Test
    @DisplayName("Deleting avatar file raises FileIOError")
    fun deleteAvatarFile_2_test() {
        val exception1 = Exception("Exception 1")

        every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns FileIOError(message = "Unable to delete $avatarId1 file", exception = exception1).left()

        val result = usersManager.deleteAvatarFile(avatarId1)

        assert(result.isLeft())
        assert(result.isLeft { it == FileIOError(message = "Unable to delete $avatarId1 file", exception = exception1) })
    }

    @Test
    @DisplayName("Deleting avatar file raises SError")
    fun deleteAvatarFile_3_test() {
        val exception1 = Exception("Exception 1")

        every { filesRepositoryMock.deleteUserAvatarFile(avatarId1) } returns SError(message = "Unable to delete $avatarId1 file", exception = exception1).left()

        val result = usersManager.deleteAvatarFile(avatarId1)

        assert(result.isLeft())
        assert(result.isLeft { it == SError(message = "Unable to delete $avatarId1 file", exception = exception1) })
    }
}
