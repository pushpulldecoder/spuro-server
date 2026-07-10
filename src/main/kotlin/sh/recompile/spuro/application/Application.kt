package sh.recompile.spuro.application

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.boolean
import com.github.ajalt.clikt.parameters.types.int
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.engine.*
import io.ktor.server.http.content.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.cachingheaders.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.forwardedheaders.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.slf4j.event.Level
import sh.recompile.spuro.api.v1.resource.beacon.BeaconResource
import sh.recompile.spuro.api.v1.resource.beacon.beaconResource
import sh.recompile.spuro.api.v1.resource.importer.ImporterResource
import sh.recompile.spuro.api.v1.resource.importer.importerResource
import sh.recompile.spuro.api.v1.resource.points.PointsResource
import sh.recompile.spuro.api.v1.resource.points.pointsResource
import sh.recompile.spuro.api.v1.resource.pois.PoiResource
import sh.recompile.spuro.api.v1.resource.pois.poiResource
import sh.recompile.spuro.api.v1.resource.setup.SetupResource
import sh.recompile.spuro.api.v1.resource.setup.setupResource
import sh.recompile.spuro.api.v1.resource.user.UserResource
import sh.recompile.spuro.api.v1.resource.user.userResource
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.database.factory.DatabaseFactory
import sh.recompile.spuro.database.factory.DbConfig
import sh.recompile.spuro.database.factory.PostGisDatabaseFactory
import sh.recompile.spuro.extensions.plugins.RequestLoggingPlugin
import sh.recompile.spuro.manager.*
import sh.recompile.spuro.module.notinatim.NominatimApi
import sh.recompile.spuro.module.serverMonitor.ServerMonitor
import sh.recompile.spuro.repository.apiKeyRepository.IApiKeysRepository
import sh.recompile.spuro.repository.apiKeyRepository.LocalApiKeysRepository
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.fileRepository.LocalFilesRepository
import sh.recompile.spuro.repository.poiRepository.IPoiRepository
import sh.recompile.spuro.repository.poiRepository.LocalPoiRepository
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.pointsRepository.LocalPointsRepository
import sh.recompile.spuro.repository.userRepository.IUsersRepository
import sh.recompile.spuro.repository.userRepository.LocalUsersRepository
import sh.recompile.spuro.service.geocoder.GeocoderService
import java.io.File
import java.net.BindException


fun main(args: Array<String>): Unit = Spuro().main(args)

class Spuro : CliktCommand() {

    val host: String? by option("--host", help = "Server host (default 0.0.0.0)")
    val port: Int? by option("--port", help = "Server port (default 80)").int()

    val pgDomain: String by option(
        "--pg_domain", help = "Postgres database domain (required) jdbc:postgresql://\$pg_domain:\$pg_port/\$pg_db"
    ).required()
    val pgPort: Int by option(
        "--pg_port", help = "Postgres database port (required) jdbc:postgresql://\$pg_domain:\$pg_port/\$pg_db"
    ).int().required()
    val pgDb: String by option(
        "--pg_db", help = "Postgres database name (required) jdbc:postgresql://\$pg_domain:\$pg_port/\$pg_db"
    ).required()
    val pgUser: String by option("--pg_user", help = "Postgres database user (required)").required()
    val pgPassword: String by option("--pg_password", help = "Postgres database password (required)").required()

    val dataPath: String by option("--data_path", help = "Path for data directory").required()

    val isDebug: Boolean? by option("--is_debug", help = "Is debugging").boolean()

    override fun run() {
        val appConfig = AppConfig(
            host = host ?: "0.0.0.0", port = port ?: 8080, postgresDomain = pgDomain, postgresPort = pgPort, postgresDb = pgDb, postgresUser = pgUser, postgresPassword = pgPassword, dataPath = dataPath, isDebug = isDebug ?: false
        )

        mLogger.debug("{appConfig}", appConfig)
        mLogger.debug("Absolute data path at {dataPath}", File(appConfig.dataPath).absolutePath)

        val engine = EngineConnectorBuilder().apply {
            host = appConfig.host
            port = appConfig.port
        }

        val serverMonitor = ServerMonitor()

        val server = embeddedServer(factory = Netty, configure = {
            connectors.add(engine)
        }, module = {
            module(appConfig)
        })

        try {
            serverMonitor.addObserver(events = server.monitor)
            server.start(wait = true)
        } catch (e: BindException) {
            serverMonitor.removeObserver(events = server.monitor)
            server.stop()
            mLogger.error("${appConfig.port} port on ${appConfig.host} already in use")
            mLogger.error(e)
        }
    }

    fun Application.module(appConfig: AppConfig) {
        val dbConfig = DbConfig(appConfig)
        val databaseFactory: DatabaseFactory = PostGisDatabaseFactory()
        databaseFactory.migrate(dbConfig)
        val database = databaseFactory.buildDatabase(dbConfig)

        val userRepository: IUsersRepository = LocalUsersRepository(database)
        val apiKeyRepository: IApiKeysRepository = LocalApiKeysRepository(database)
        val pointsRepository: IPointsRepository = LocalPointsRepository(database)
        val poiRepository: IPoiRepository = LocalPoiRepository(database)
        val fileRepository: IFilesRepository = LocalFilesRepository(appConfig)

        val setupResource = SetupResource()
        val userResource = UserResource()
        val beaconResource = BeaconResource()
        val pointsResource = PointsResource()
        val poiResource = PoiResource()
        val importerResource = ImporterResource()

        val usersManager = UsersManager()
        val apiKeysManager = ApiKeysManager()
        val pointsManager = PointsManager()
        val poisManager = PoisManager()
        val importsManager = ImportsManager()

        val nominatimApi = NominatimApi()
        val geocoderService = GeocoderService()

        val koinModules = module {
            single { appConfig }

            single<NominatimApi>{ nominatimApi }
            single<GeocoderService> { geocoderService }

            single<IUsersRepository> { userRepository }
            single<IApiKeysRepository> { apiKeyRepository }
            single<IFilesRepository> { fileRepository }
            single<IPointsRepository> { pointsRepository }
            single<IPoiRepository> { poiRepository }

            single { setupResource }
            single { userResource }
            single { beaconResource }
            single { pointsResource }
            single { poiResource }
            single { importerResource }

            single<UsersManager> { usersManager }
            single<ApiKeysManager> { apiKeysManager }
            single<PointsManager> { pointsManager }
            single<PoisManager> { poisManager }
            single<ImportsManager> { importsManager }
        }

        install(Koin) {
            modules(koinModules)
        }

        install(CORS) {
            allowHeader(HttpHeaders.IfNoneMatch)
            allowHeader(HttpHeaders.ContentType)
            allowHeader(HttpHeaders.Authorization)
            anyMethod()
            anyHost()   // !!! set from config
        }

        install(CachingHeaders) {
            options { call, outgoingContent ->
                when (outgoingContent.contentType?.withoutParameters()) {
                    ContentType.Text.CSS -> CachingOptions(CacheControl.MaxAge(maxAgeSeconds = 24 * 60 * 60))
                    else -> null
                }
            }
        }

        if (appConfig.isDebug) {
            install(CallLogging) {
                level = Level.INFO
            }
        }
        install(Resources)

        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = false
                    isLenient = true
                    ignoreUnknownKeys = true
                    explicitNulls = false
                }
            )
        }

        install(StatusPages) {
            exception<Exception> { call, e ->
                call.respond(HttpStatusCode.BadRequest, "Invalid request format")
                mLogger.error(e)
                mLogger.error("exception")
            }
            this.unhandled {
                mLogger.error("Unhandled exception occurred", it)
            }
        }

//        install(Compression) {
//            gzip {
//                priority = 0.9
//                matchContentType(
//                    ContentType.Application.JavaScript
//                )
//            }
//            deflate {
//                priority = 1.0
//                matchContentType(
//                    ContentType.Text.Any
//                )
//            }
//        }

//        install(StatusPages) {
//            exception<ContentTransformationException> { call, _ ->
//                call.respond(HttpStatusCode.BadRequest, "Invalid request format")
//            }
//            exception<io.ktor.server.plugins.ContentTransformationException> { call, _ ->
//                call.respond(HttpStatusCode.BadRequest, "Invalid request format")
//            }
//        }

        val spuroAuthenticator = SpuroAuthenticator()
        install(Authentication) {
            spuroAuthenticator.basicValidator(authenticationConfig = this)
            spuroAuthenticator.jwtValidator(authenticationConfig = this)
            spuroAuthenticator.apiKeyValidator(authenticationConfig = this)
        }

        install(RequestLoggingPlugin)
        install(ForwardedHeaders) // WARNING: for security, do not include this if not behind a reverse proxy
        install(XForwardedHeaders) // WARNING: for security, do not include this if not behind a reverse proxy


        routing {
            staticFiles(".well-known", File("${appConfig.dataPath}/certs"), "jwks.json")
            staticFiles("avatar", File("${appConfig.dataPath}/avatar"))

            setupResource()
            userResource()
            beaconResource()
            pointsResource()
            poiResource()
            importerResource()
        }
    }

    companion object {
        val mLogger = noCoLogger<Spuro>()
    }
}
