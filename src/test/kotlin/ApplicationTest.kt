package sh.recompile

import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals


class ApplicationTest {

    val BASE_URL = "https://spuro.tailnet.absurd.cafe"

    @Test
    fun testRoot() = testApplication {
        application {
        }
        client.get("$BASE_URL/api/v1/user/ping ").apply {
            assertEquals(HttpStatusCode.OK, status)
        }
    }

////    @Test
////    fun testRpc() = testApplication {
////        application {
////            configureFrameworks()
////        }
////
////        val ktorClient = createClient {
////            install(WebSockets)
////            install(Krpc)
////        }
////
////        val rpcClient = ktorClient.rpc("/api") {
////            rpcConfig {
////                serialization {
////                    json()
////                }
////            }
////        }
////
////        val service = rpcClient.withService<SampleService>()
////
////        val response = service.hello(Data("client"))
////
////        assertEquals("Server: client", response)
////    }
//
}
