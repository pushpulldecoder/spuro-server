package sh.recompile.sh.recompile.spuro.api.v1

import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import sh.recompile.spuro.api.v1.setup.setupResource
import kotlin.test.Test
import kotlin.test.assertEquals


class ApplicationTest {
    @Test
    fun testRoot() = testApplication {
        application {
            routing {
                setupResource()
            }
        }
        val response = client.get("/api/v1/ping")
        assertEquals(HttpStatusCode.OK, response.status)
    }
}