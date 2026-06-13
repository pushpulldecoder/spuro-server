package sh.recompile.spuro.api.v1.resource.points.model

import sh.recompile.spuro.api.v1.pagination.Page
import sh.recompile.spuro.api.v1.pagination.PageModel
import sh.recompile.spuro.model.extendedPointAdaptable.ExtendedPointData


typealias PointsPageModel = Page<List<ExtendedPointData>>

val EmptyPointsPageModel = PointsPageModel(
    data = emptyList(),
    page = PageModel.Empty
)
