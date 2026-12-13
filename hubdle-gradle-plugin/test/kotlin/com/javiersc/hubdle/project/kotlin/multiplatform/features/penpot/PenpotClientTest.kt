package com.javiersc.hubdle.project.kotlin.multiplatform.features.penpot

import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotClient
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import org.gradle.api.GradleException

/** The Penpot API calls, against a local server: the tests never call Penpot. */
internal class PenpotClientTest {

    private val requests: MutableList<String> = mutableListOf()

    private val server: HttpServer =
        HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            createContext("/api/rpc/command/") { exchange -> handle(exchange) }
            start()
        }

    private val url: String = "http://127.0.0.1:${server.address.port}"

    @AfterTest
    fun stop() {
        server.stop(0)
    }

    private fun handle(exchange: HttpExchange) {
        val authorization: String? = exchange.requestHeaders.getFirst("Authorization")
        val accept: String? = exchange.requestHeaders.getFirst("Accept")
        requests += "${exchange.requestMethod} ${exchange.requestURI} $accept"
        if (authorization != "Token secret") {
            exchange.sendResponseHeaders(403, -1)
            exchange.close()
            return
        }
        when (exchange.requestURI.path.substringAfterLast("/")) {
            "get-file" -> {
                exchange.responseHeaders.add("ETag", "\"profile-1-revn-42\"")
                exchange.sendResponseHeaders(200, -1)
            }
            "get-file-tokens" -> {
                val body: ByteArray = """{"core":{}}""".toByteArray()
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.write(body)
            }
            else -> exchange.sendResponseHeaders(404, -1)
        }
        exchange.close()
    }

    @Test
    fun `file etag with a head request 1`() {
        PenpotClient(server = url, token = "secret")
            .fileETag("file-1")
            .shouldBe("\"profile-1-revn-42\"")
        requests.shouldBe(listOf("HEAD /api/rpc/command/get-file?id=file-1 application/json"))
    }

    @Test
    fun `file tokens as json 1`() {
        PenpotClient(server = "$url/", token = "secret")
            .fileTokens("file-1")
            .shouldBe("""{"core":{}}""")
        requests.shouldBe(
            listOf("GET /api/rpc/command/get-file-tokens?file-id=file-1 application/json")
        )
    }

    @Test
    fun `wrong token fails without showing it 1`() {
        val message: String =
            shouldThrow<GradleException> {
                    PenpotClient(server = url, token = "wrong").fileTokens("file-1")
                }
                .message
                .orEmpty()
        message.shouldBe(
            "Penpot answered $url/api/rpc/command/get-file-tokens?file-id=file-1 with 403: the " +
                "access token is not valid or has no access to the file"
        )
        message.shouldNotContain("wrong")
    }

    @Test
    fun `unreachable penpot fails 1`() {
        server.stop(0)
        shouldThrow<GradleException> { PenpotClient(server = url, token = "secret").fileETag("f") }
            .message
            .shouldBe("Penpot can't be reached at $url/api/rpc/command/get-file?id=f")
    }
}
