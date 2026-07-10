package sh.recompile.spuro.api.v1.resource.points.requestModel

import sh.recompile.spuro.api.v1.pagination.Page
import sh.recompile.spuro.model.soloPoint.SoloPoint


typealias GetPointsModel = Page<List<SoloPoint>>

