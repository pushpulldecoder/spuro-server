package sh.recompile.sh.recompile.spuro.api.v1.resource.setup


import io.mockk.mockk
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.manager.UsersManager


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