package sh.recompile.spuro.api.v1.pagination

import kotlinx.serialization.Serializable


@Serializable
data class PageMetaInfo(
    val page: Int,
    val pageSize: Int,
    val total: Long,
    val totalPages: Long,
) {
    companion object {
        val Empty = PageMetaInfo(0, 0, 0, 0)
    }
}

@Serializable
data class Page<T>(
    val data: T,
    val page: PageMetaInfo
)
