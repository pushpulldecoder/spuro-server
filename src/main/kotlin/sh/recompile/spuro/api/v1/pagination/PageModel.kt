package sh.recompile.spuro.api.v1.pagination

import kotlinx.serialization.Serializable


@Serializable
data class PageModel(
    val page: Int,
    val pageSize: Int,
    val total: Long,
    val totalPages: Long,
) {
    companion object {
        val Empty = PageModel(0, 0, 0, 0)
    }
}

@Serializable
data class Page<T>(
    val data: T,
    val page: PageModel
)
