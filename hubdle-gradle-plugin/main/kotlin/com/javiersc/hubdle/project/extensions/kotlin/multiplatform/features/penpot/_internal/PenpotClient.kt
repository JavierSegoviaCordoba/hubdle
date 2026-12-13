package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal

import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

internal const val PenpotAccessToken: String = "PENPOT_ACCESS_TOKEN"

/** The Penpot RPC API: `Authorization: Token …` and JSON instead of Transit. */
internal class PenpotClient(server: String, private val token: String) {

    private val rpc: String = "${server.trimEnd('/')}/api/rpc/command"

    private val client: HttpClient =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()

    /**
     * The ETag of the file, which changes with any change in it. A `HEAD` takes about 0.1 s, while
     * the `GET` downloads the whole file, which can be tens of MB.
     */
    fun fileETag(fileId: String): String? {
        val request: HttpRequest =
            request("get-file?id=${fileId.encoded()}")
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .build()
        val response: HttpResponse<Void> = send(request, HttpResponse.BodyHandlers.discarding())
        return response.headers().firstValue("ETag").orElse(null)
    }

    /** The tokens of the file, in DTCG JSON. */
    fun fileTokens(fileId: String): String {
        val request: HttpRequest =
            request("get-file-tokens?file-id=${fileId.encoded()}").GET().build()
        return send(request, HttpResponse.BodyHandlers.ofString()).body()
    }

    private fun request(command: String): HttpRequest.Builder =
        HttpRequest.newBuilder(URI.create("$rpc/$command"))
            .timeout(Duration.ofSeconds(60))
            .header("Authorization", "Token $token")
            .header("Accept", "application/json")

    private fun <T> send(
        request: HttpRequest,
        handler: HttpResponse.BodyHandler<T>,
    ): HttpResponse<T> {
        val response: HttpResponse<T> =
            try {
                client.send(request, handler)
            } catch (exception: IOException) {
                throw GradleException("Penpot can't be reached at ${request.uri()}", exception)
            } catch (exception: InterruptedException) {
                Thread.currentThread().interrupt()
                throw GradleException("The request to Penpot was interrupted", exception)
            }
        val status: Int = response.statusCode()
        if (status !in 200..299) {
            val reason: String =
                when (status) {
                    401,
                    403 -> "the access token is not valid or has no access to the file"
                    404 -> "the file doesn't exist"
                    else -> "HTTP $status"
                }
            throw GradleException("Penpot answered ${request.uri()} with $status: $reason")
        }
        return response
    }

    private fun String.encoded(): String = URLEncoder.encode(this, Charsets.UTF_8)
}

/**
 * The ETag of a Penpot file, or nothing without a token or a connection. It is a task input, so the
 * check comes from the build cache while the file doesn't change.
 */
internal abstract class PenpotETagValueSource :
    ValueSource<String, PenpotETagValueSource.Parameters> {

    internal interface Parameters : ValueSourceParameters {
        val server: Property<String>
        val fileId: Property<String>
        val token: Property<String>
    }

    override fun obtain(): String? {
        val token: String = parameters.token.orNull ?: return null
        val fileId: String = parameters.fileId.orNull ?: return null
        return try {
            PenpotClient(server = parameters.server.get(), token = token).fileETag(fileId)
        } catch (_: GradleException) {
            null
        }
    }
}
