package sh.recompile

import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.rpc.krpc.ktor.client.Krpc
import kotlinx.rpc.krpc.ktor.client.rpc
import kotlinx.rpc.krpc.ktor.client.rpcConfig
import kotlinx.rpc.krpc.serialization.json.json
import kotlinx.rpc.withService


//class TrackGpsLoggerRouteTest {
//
//    @Test
//    fun testRoot() = testApplication {
//        application {
//            module()
//        }
//        client.get("ping").apply {
//            assertEquals(HttpStatusCode.OK, status)
//        }
//    }
//
//}
