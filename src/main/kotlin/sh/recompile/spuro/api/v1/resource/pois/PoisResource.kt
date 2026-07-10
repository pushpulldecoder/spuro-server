package sh.recompile.spuro.api.v1.resource.pois

import io.klogging.noCoLogger
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.resources.*
import io.ktor.server.routing.*
import io.ktor.utils.io.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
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


class PoiResource : ApiV1(), KoinComponent {
    val logger = noCoLogger<PoiResource>()
    val poisManager: PoisManager by inject()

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
}

@OptIn(InternalAPI::class)
fun Route.poiResource() {
    val logger = noCoLogger<PoiResource>()
    val poiResource = PoiResource()

    authenticate(SpuroAuthenticator.AUTH_JWT, SpuroAuthenticator.AUTH_API_KEY) {
        post<PoisRoute, PostPoiModel> { _, data ->
            poiResource.onAuthenticate(
                checkAccessCondition = { true }
            ) {
                val apiResponse = poiResource.putPoi(data)
                call.respond(apiResponse = apiResponse)
            }
        }

        get<PoisRoute> {
            poiResource.onAuthenticate(
                checkAccessCondition = { true }
            ) {
                val apiResponse = poiResource.getAllPoi()
                call.respond(apiResponse = apiResponse)
            }
        }
    }
}
