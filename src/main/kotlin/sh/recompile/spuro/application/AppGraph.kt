package sh.recompile.spuro.application

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import org.jetbrains.exposed.v1.jdbc.Database
import sh.recompile.spuro.api.v1.resource.beacons.BeaconsResource
import sh.recompile.spuro.api.v1.resource.importer.ImportsResource
import sh.recompile.spuro.api.v1.resource.points.PointsResource
import sh.recompile.spuro.api.v1.resource.pois.PoisResource
import sh.recompile.spuro.api.v1.resource.setup.SetupResource
import sh.recompile.spuro.api.v1.resource.users.UserResource
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.database.factory.DbConfig
import sh.recompile.spuro.manager.*
import sh.recompile.spuro.module.notinatim.NominatimApi
import sh.recompile.spuro.repository.apiKeyRepository.IApiKeysRepository
import sh.recompile.spuro.repository.apiKeyRepository.LocalApiKeysRepository
import sh.recompile.spuro.repository.fileRepository.IFilesRepository
import sh.recompile.spuro.repository.fileRepository.LocalFilesRepository
import sh.recompile.spuro.repository.poisRepository.IPoisRepository
import sh.recompile.spuro.repository.poisRepository.LocalPoisRepository
import sh.recompile.spuro.repository.pointsRepository.IPointsRepository
import sh.recompile.spuro.repository.pointsRepository.LocalPointsRepository
import sh.recompile.spuro.repository.usersRepository.IUsersRepository
import sh.recompile.spuro.repository.usersRepository.LocalUsersRepository
import sh.recompile.spuro.service.geocoder.GeocoderService


@DependencyGraph(AppScope::class)
interface AppGraph {
    @DependencyGraph.Factory
    fun interface Factory {
        fun create(
            @Provides appConfig: AppConfig,
            @Provides dbConfig: DbConfig,
            @Provides database: Database
        ): AppGraph
    }

    val spuroAuthenticator: SpuroAuthenticator


//    Repositories

    val userRepository: IUsersRepository
    @Binds
    val LocalUsersRepository.bind: IUsersRepository

    val apiKeysRepository: IApiKeysRepository
    @Binds
    val LocalApiKeysRepository.bind: IApiKeysRepository

    val filesRepository: IFilesRepository
    @Binds
    val LocalFilesRepository.bind: IFilesRepository

    val pointsRepository: IPointsRepository
    @Binds
    val LocalPointsRepository.bind: IPointsRepository

    val poisRepository: IPoisRepository
    @Binds
    val LocalPoisRepository.bind: IPoisRepository

    //    Resource managers
    val usersManager: UsersManager
    val apiKeysManager: ApiKeysManager
    val pointsManager: PointsManager
    val poisManager: PoisManager
    val importsManager: ImportsManager

    //    Ktor resource routes
    val setupResource: SetupResource
    val userResource: UserResource
    val beaconsResource: BeaconsResource
    val pointsResource: PointsResource
    val poisResource: PoisResource
    val importsResource: ImportsResource

    //    Modules
    val nominatimApi: NominatimApi
    val geocoderService: GeocoderService
}