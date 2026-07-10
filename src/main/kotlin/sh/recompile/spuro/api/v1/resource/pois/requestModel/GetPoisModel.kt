package sh.recompile.spuro.api.v1.resource.pois.requestModel

import sh.recompile.spuro.api.v1.pagination.Page
import sh.recompile.spuro.database.model.PoiModel


typealias GetPoisPageModel = Page<List<PoiModel>>

