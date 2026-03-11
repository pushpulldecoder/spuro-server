package sh.recompile.spuro.extensions.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.*
import sh.recompile.spuro.application.Spuro


val RequestLoggingPlugin = createApplicationPlugin(name = "RequestLoggingPlugin") {
    onCall { call ->
//        val scheme = call.request.origin.scheme
//        val originServerHost = call.request.origin.serverHost
//        val path = call.request.origin.uri
//
//
//        Spuro.mLogger.info("{method} - {url}", call.request.origin.method, "$scheme://$originServerHost:$path")
    }

    this.onCallRespond { call, _ ->
        val scheme = call.request.origin.scheme
        val originServerHost = call.request.origin.serverHost
        val path = call.request.origin.uri

        Spuro.mLogger.debug("{method} - {url}", call.request.origin.method, "$scheme://$originServerHost$path")
        Spuro.mLogger.debug("{response}", call.response.status())
    }
}
