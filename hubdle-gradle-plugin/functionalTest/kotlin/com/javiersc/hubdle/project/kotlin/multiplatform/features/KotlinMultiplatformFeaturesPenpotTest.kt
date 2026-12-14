package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.hubdle.hubdle.gradle.plugin.HubdleGradlePluginProjectData.RootDirAbsolutePath
import com.javiersc.hubdle.project.fixtures.KotlinVersionEnv
import com.javiersc.hubdle.project.fixtures.KotlinVersionRegexOrEmptyOrNull
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.net.InetSocketAddress
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.condition.EnabledIfSystemProperty

/**
 * The main path of `penpot()` against a fake Penpot: the tokens are downloaded, checked and turned
 * into a theme that compiles with Material 3; then a change in Penpot fails the check.
 */
internal class KotlinMultiplatformFeaturesPenpotTest : GradleTestKitTest() {

    private val penpotTokens: String =
        checkNotNull(this::class.java.getResource("/penpot/get-file-tokens.json")).readText()

    @Test
    @EnabledIfSystemProperty(named = KotlinVersionEnv, matches = KotlinVersionRegexOrEmptyOrNull)
    fun penpot() {
        val penpot = FakePenpot(tokens = penpotTokens, etag = "\"revn-1\"")
        try {
            gradleTestKitTest("kotlin/multiplatform/features/penpot") {
                copyHubdleCatalog()
                val penpotArguments: Array<String> =
                    arrayOf(
                        "-Ppenpot.test.server=${penpot.url}",
                        "-PPENPOT_ACCESS_TOKEN=test-token",
                        "--no-scan",
                        "--build-cache",
                    )
                val tokensFile: File = projectDir.resolve("common/main/penpot/tokens.json")

                gradlew("updatePenpotTokens", *penpotArguments)
                    .outcome(":updatePenpotTokens")
                    .shouldBe(TaskOutcome.SUCCESS)
                with(tokensFile.readText()) {
                    shouldContain("  \"\$metadata\": {\n    \"tokenSetOrder\": [")
                    shouldNotContain("activeThemes")
                }

                val build: BuildResult = gradlew("checkPenpotTokens", "assemble", *penpotArguments)
                build.outcome(":checkPenpotTokens").shouldBe(TaskOutcome.SUCCESS)
                build.outcome(":generatePenpotTokens").shouldBe(TaskOutcome.SUCCESS)
                build.outcome(":compileKotlinJvm").shouldBe(TaskOutcome.SUCCESS)
                projectDir
                    .resolve("build/generated/penpot/kotlin/com/knorvic/design/KnorvicTheme.kt")
                    .shouldExist()

                gradlew("checkPenpotTokens", *penpotArguments)
                    .outcome(":checkPenpotTokens")
                    .shouldBe(TaskOutcome.UP_TO_DATE)

                penpot.tokens = penpotTokens.replace("#3E8E7E", "#3E8E7F")
                penpot.etag = "\"revn-2\""
                withArguments("checkPenpotTokens", *penpotArguments)
                    .buildAndFail()
                    .output
                    .shouldContain("The Penpot tokens changed. Run `./gradlew updatePenpotTokens`")

                penpot.requests.forEach { request -> request.shouldContain("Token test-token") }
            }
        } finally {
            penpot.stop()
        }
    }

    private fun GradleRunner.copyHubdleCatalog() {
        val hubdleTomlDestination: File =
            projectDir.resolve("gradle/hubdle.libs.versions.toml").apply {
                parentFile.mkdirs()
                createNewFile()
            }
        File(RootDirAbsolutePath)
            .resolve("gradle/hubdle.libs.versions.toml")
            .copyTo(target = hubdleTomlDestination, overwrite = true)
    }

    private fun BuildResult.outcome(task: String): TaskOutcome =
        task(task).shouldNotBeNull().outcome
}

/** Answers the two Penpot calls that the tasks do. */
private class FakePenpot(@Volatile var tokens: String, @Volatile var etag: String) {

    val requests: MutableList<String> = java.util.Collections.synchronizedList(mutableListOf())

    private val server: HttpServer =
        HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            createContext("/api/rpc/command/") { exchange -> handle(exchange) }
            start()
        }

    val url: String = "http://127.0.0.1:${server.address.port}"

    private fun handle(exchange: HttpExchange) {
        requests += exchange.requestHeaders.getFirst("Authorization").orEmpty()
        when (exchange.requestURI.path.substringAfterLast("/")) {
            "get-file" -> {
                exchange.responseHeaders.add("ETag", etag)
                exchange.sendResponseHeaders(200, -1)
            }
            "get-file-tokens" -> {
                val body: ByteArray = tokens.toByteArray()
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.write(body)
            }
            else -> exchange.sendResponseHeaders(404, -1)
        }
        exchange.close()
    }

    fun stop() {
        server.stop(0)
    }
}
