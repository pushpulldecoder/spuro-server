package sh.recompile.sh.recompile.spuro.api.v1.resource.setup


import arrow.core.raise.context.Raise
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.database.model.UserEntity
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.PutUserError


class SetupResourceTest {

    val appConfig = mockk<AppConfig>()
    val usersManager = mockk<UsersManager>()



    @BeforeAll
    fun setup(appConfig: AppConfig, usersManager: UsersManager) {
    }


    @Test
    fun register_test() {

    }
}