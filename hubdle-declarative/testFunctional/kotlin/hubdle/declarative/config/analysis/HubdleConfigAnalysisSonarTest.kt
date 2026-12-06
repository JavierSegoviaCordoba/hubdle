package hubdle.declarative.config.analysis

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.Properties
import kotlin.test.Test

internal class HubdleConfigAnalysisSonarTest {

    @Test
    fun `GIVEN sonar WHEN analyzing THEN the Sonar properties are set by Hubdle`() {
        val projectDir: File = xdlSandbox("config/analysis/sonar")
        val dumpFile: File = projectDir.resolve("build/sonar.properties")
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    projectDir,
                    mapOf("ANALYSIS_SONAR_TOKEN" to "sonar-token"),
                    "sonar",
                    "-D$DUMP_TO_FILE=${dumpFile.absolutePath}",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldContain(SONAR_ENABLED_LOG)
        output.shouldContain(
            lifecycle("sonar") { "Project ':' is analyzed by Sonar on 'https://sonarcloud.io'" }
        )
        val properties: Properties = Properties().apply { dumpFile.reader().use(::load) }
        val sources: String = projectDir.resolve("main/kotlin").canonicalPath
        val tests: String = projectDir.resolve("test/kotlin").canonicalPath
        properties.getProperty("sonar.host.url").shouldBe("https://sonarcloud.io")
        properties.getProperty("sonar.token").shouldBe("sonar-token")
        properties.getProperty("sonar.organization").shouldBe("javiersc")
        properties.getProperty("sonar.projectKey").shouldBe("com.kotlin.jvm:sonar")
        properties.getProperty("sonar.projectName").shouldBe("sonar")
        File(properties.getProperty("sonar.sources")).canonicalPath.shouldBe(sources)
        File(properties.getProperty("sonar.tests")).canonicalPath.shouldBe(tests)
        properties.getProperty("sonar.coverage.exclusions").shouldContain("**/test/kotlin/**")
        properties
            .getProperty("sonar.coverage.jacoco.xmlReportPaths")
            .replace('\\', '/')
            .shouldEndWith("build/reports/kover/xml/report.xml")
        properties
            .getProperty("sonar.kotlin.detekt.reportPaths")
            .replace('\\', '/')
            .shouldEndWith("build/reports/detekt/detekt.xml")
        properties.getProperty("sonar.exclusions").replace('\\', '/').shouldEndWith("build/**/*")
    }

    @Test
    fun `GIVEN sonar disabled WHEN building THEN the Sonar plugin is not applied`() {
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    xdlSandbox("config/analysis/sonar-disabled"),
                    "tasks",
                    "--all",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldContain(ANALYSIS_ENABLED_LOG)
        output.shouldNotContain(SONAR_ENABLED_LOG)
        output.shouldNotContain("sonar - ")
    }
}

private const val DUMP_TO_FILE: String = "sonar.scanner.internal.dumpToFile"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private val ANALYSIS_ENABLED_LOG: String =
    lifecycle("analysis") { "Feature 'analysis' enabled on ':'" }

private val SONAR_ENABLED_LOG: String = lifecycle("sonar") { "Feature 'sonar' enabled on ':'" }
