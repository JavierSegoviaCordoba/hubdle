package hubdle.declarative.config.publishing.maven.pom

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigPublishingMavenPomTest {

    @Test
    fun `GIVEN pom WHEN publishing THEN its values override the properties`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/pom")
        build(projectDir).shouldContain(POM_ENABLED_LOG)
        val pom: String = projectDir.pom
        pom.shouldContain("<name>Custom name</name>")
        pom.shouldContain("<description>Custom description</description>")
        pom.shouldContain("<url>https://github.com/JavierSegoviaCordoba/sandbox-project</url>")
        pom.shouldContain("<name>MIT</name>")
        pom.shouldContain("<url>https://www.apache.org/licenses/LICENSE-2.0.txt</url>")
        pom.shouldContain("<id>JavierSegoviaCordoba</id>")
        pom.shouldContain("<email>custom@example.com</email>")
        pom.shouldContain("<url>https://github.com/example/custom</url>")
        pom.shouldNotContain("Sandbox name")
        pom.occurrences("<license>").shouldBe(1)
        pom.occurrences("<developer>").shouldBe(1)
    }

    @Test
    fun `GIVEN pom disabled WHEN publishing THEN the properties are used`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/pom-disabled")
        build(projectDir).shouldNotContain(POM_ENABLED_LOG)
        val pom: String = projectDir.pom
        pom.shouldContain("<name>Sandbox name</name>")
        pom.shouldContain("<name>The Apache License, Version 2.0</name>")
        pom.shouldContain("<email>javier@segoviacordoba.com</email>")
        pom.shouldNotContain("Custom")
    }
}

private const val BASE_PATH: String = "config/publishing/maven/pom"

private const val VERSION: String = "9.8.3-alpha.4"

private val POM_ENABLED_LOG: String = lifecycle("pom") { "Feature 'pom' enabled on ':'" }

private val File.pom: String
    get() =
        resolve(
                "build/mavenLocalBuildTest/repository/com/kotlin/jvm/sandbox-project/$VERSION/" +
                    "sandbox-project-$VERSION.pom"
            )
            .readText()

private fun String.occurrences(value: String): Int = windowed(value.length).count(value::equals)

private fun build(projectDir: File): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            "publishToMavenLocalBuildTest",
            "-Phubdle.logging.enabled=true",
        )
        .output
