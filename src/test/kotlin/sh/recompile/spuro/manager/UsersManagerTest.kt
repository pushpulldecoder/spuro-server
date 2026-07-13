package sh.recompile.sh.recompile.spuro.manager

import arrow.core.left
import arrow.core.raise.context.Raise
import arrow.core.raise.context.raise
import arrow.core.raise.either
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createDynamicGraphFactory
import `in`.rcard.assertj.arrowcore.EitherAssert
import `in`.rcard.assertj.arrowcore.RaiseAssert
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import org.jetbrains.exposed.v1.jdbc.Database
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import sh.recompile.spuro.application.AppConfig
import sh.recompile.spuro.application.AppGraph
import sh.recompile.spuro.database.factory.DbConfig
import sh.recompile.spuro.manager.UsersManager
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.usersRepository.IUsersRepository
import sh.recompile.spuro.repository.usersRepository.usersRepositoryError.GetUserError
import kotlin.uuid.Uuid

val raiseMock = spyk<Raise<GetUserError>>()

class UsersManagerTest {


    val appConfig = mockk<AppConfig>()
    val dbConfig = mockk<DbConfig>()
    val database = mockk<Database>()

    lateinit var testGraph: AppGraph
    lateinit var usersManager: UsersManager

    @BeforeEach
    fun initialize() {

        testGraph = createDynamicGraphFactory<AppGraph.Factory>(FakeBindings).create(
            appConfig = appConfig,
            dbConfig = dbConfig,
            database = database,
        )
    }

    @Test
    fun getUser_test() {

        RaiseAssert.assertThat {
            testGraph.usersManager.getUser(Uuid.parse("98cd2944-05a7-4ac5-9779-892707adfd51"))
        }.raises(GetUserError.UserNotFound)

    }

    @BindingContainer
    object FakeBindings {
        val fakeUsersRepository = mockk<IUsersRepository>()
        @Provides fun provideUsersRepository(): IUsersRepository = fakeUsersRepository
        @Provides fun provideFilesRepository(): IFilesRepository = mockk()

        init {

            every {
                with(raiseMock) {
                    fakeUsersRepository.getUser(any<Uuid>())
                }
            } answers {
                raiseMock.raise(GetUserError.UserNotFound)
            }


        }
    }

}
