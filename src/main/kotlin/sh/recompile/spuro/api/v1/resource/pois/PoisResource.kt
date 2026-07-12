package sh.recompile.spuro.api.v1.resource.pois

import dev.zacsweers.metro.Inject
import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import sh.recompile.spuro.api.v1.ApiResponse
import sh.recompile.spuro.api.v1.ApiV1
import sh.recompile.spuro.api.v1.pagination.PageMetaInfo
import sh.recompile.spuro.api.v1.resource.pois.requestModel.GetPoisPageModel
import sh.recompile.spuro.api.v1.resource.pois.requestModel.PostPoiModel
import sh.recompile.spuro.api.v1.resource.pois.requestModel.toNewPoiModel
import sh.recompile.spuro.api.v1.respond
import sh.recompile.spuro.authenticator.SpuroAuthenticator
import sh.recompile.spuro.authenticator.UserPrincipal
import sh.recompile.spuro.manager.PoisManager
import kotlin.uuid.ExperimentalUuidApi


@Inject
class PoisResource(
    private val poisManager: PoisManager
) : ApiV1() {
    val logger = noCoLogger<PoisResource>()

    @OptIn(ExperimentalUuidApi::class)
    context(userPrincipal: UserPrincipal.Authorized)
    fun putPoi(postPoiModel: PostPoiModel): ApiResponse<Unit> {
        poisManager.putPoi(userId = userPrincipal.userId, poiModel = postPoiModel.toNewPoiModel())
        return ApiResponse.Ok(status = HttpStatusCode.OK, data = Unit)
    }

    @OptIn(ExperimentalUuidApi::class)
    context(userPrincipal: UserPrincipal.Authorized)
    fun getAllPoi(): ApiResponse<GetPoisPageModel> {
        val poiList = poisManager.getPoi(userPrincipal.userId)
        val pageMetaInfo = PageMetaInfo(
            page = 1,
            pageSize = poiList.size,
            total = poiList.size.toLong(),
            totalPages = 1,
        )
        val getPoisPageModel = if (poiList.isEmpty()) GetPoisPageModel(data = listOf(), page = PageMetaInfo.Empty) else GetPoisPageModel(
            data = poiList,
            page = pageMetaInfo,
        )
        return ApiResponse.Ok(status = HttpStatusCode.OK, data = getPoisPageModel)
    }

    context(route: Route)
    override fun buildRoute() {
        with(route) {
            authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
                post<PoisRoute, PostPoiModel> { _, data ->
                    this@PoisResource.onAuthenticate(
                        checkAccessCondition = { true }
                    ) {
                        val apiResponse = this@PoisResource.putPoi(data)
                        call.respond(apiResponse = apiResponse)
                    }
                }

                get<PoisRoute> {
                    this@PoisResource.onAuthenticate(
                        checkAccessCondition = { true }
                    ) {
                        val apiResponse = this@PoisResource.getAllPoi()
                        call.respond(apiResponse = apiResponse)
                    }
                }
            }
        }
    }
}
