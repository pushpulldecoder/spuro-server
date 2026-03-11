package sh.recompile.spuro.api.old2.actions

import io.ktor.resources.*
import sh.recompile.spuro.api.old2.ApiV1Utils


@Resource(path = "${ApiV1Utils.BASE_PATH}/actions")
class ActionsStr {
    @Resource(path = "unstage")
    class Unstage(val parent: ActionsStr = ActionsStr())
}
