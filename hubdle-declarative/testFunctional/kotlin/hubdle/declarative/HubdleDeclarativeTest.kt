package hubdle.declarative

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.gradle.testkit.test.extensions.TestKitTest
import hubdle.declarative.config.HubdleConfigReaction
import hubdle.declarative.config.analysis.HubdleConfigAnalysisReaction
import hubdle.declarative.config.analysis.sonar.HubdleConfigAnalysisSonarReaction
import hubdle.declarative.config.documentation.HubdleConfigDocumentationReaction
import hubdle.declarative.config.documentation.readme.HubdleConfigDocumentationReadmeReaction
import hubdle.declarative.config.documentation.readme.badges.HubdleConfigDocumentationReadmeBadgesReaction
import hubdle.declarative.kotlin.HubdleKotlinReaction
import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner

internal class HubdleDeclarativeTest : GradleTestKitTest() {

    @Test
    fun `GIVEN a project WHEN hubdle is applied AND logging is enabled THEN hubdle declarative logs are printed`() {
        hubdleDeclarativeTest(sandboxPath = "main-hubdle") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldContainInOrder(
                    lifecycle(HubdleReaction.NAME) { "Feature 'hubdle' enabled on ':'" },
                    lifecycle(HubdleReaction.NAME) { "Registering 'fixChecks' task" },
                    lifecycle(HubdleReaction.NAME) { "Registering 'generate' task" },
                    lifecycle(HubdleReaction.NAME) { "Registering 'tests' task" },
                    lifecycle(HubdleReaction.NAME) { "Registering 'prepareKotlinIdeaImport' task" },
                )
        }
    }

    @Test
    fun `GIVEN a project WHEN all features are enabled THEN every feature is applied`() {
        hubdleDeclarativeTest(sandboxPath = "all-features") {
            val output: String =
                xdlGradlew(
                        "tasks",
                        "--all",
                        "-P",
                        "${HubdleProperties.Logging.Enabled}=true",
                        "--no-scan",
                    )
                    .output
            output.shouldContainInOrder(
                lifecycle(HubdleReaction.NAME) { "Feature 'hubdle' enabled on ':'" },
                lifecycle(HubdleConfigReaction.NAME) { "Feature 'config' enabled on ':'" },
            )
            output.shouldContain(
                lifecycle(HubdleConfigReaction.NAME) {
                    "Project ':' has changed the group to 'com.test.all-features'"
                }
            )
            output.shouldContain(
                lifecycle(HubdleConfigAnalysisReaction.NAME) { "Feature 'analysis' enabled on ':'" }
            )
            output.shouldContain(
                lifecycle(HubdleConfigAnalysisSonarReaction.NAME) {
                    "Feature 'sonar' enabled on ':'"
                }
            )
            output.shouldContain(
                lifecycle(HubdleConfigDocumentationReaction.NAME) {
                    "Feature 'documentation' enabled on ':'"
                }
            )
            output.shouldContain(
                lifecycle(HubdleConfigDocumentationReadmeReaction.NAME) {
                    "Feature 'readme' enabled on ':'"
                }
            )
            output.shouldContain(
                lifecycle(HubdleConfigDocumentationReadmeBadgesReaction.NAME) {
                    "Feature 'badges' enabled on ':'"
                }
            )
            output.shouldContain(
                lifecycle(HubdleKotlinReaction.NAME) { "Feature 'kotlin' enabled on ':'" }
            )
            output.shouldContain("writeReadmeBadges")
        }
    }

    @Test
    fun `GIVEN a project WHEN features are enabled from properties THEN only those features are applied`() {
        hubdleDeclarativeTest(sandboxPath = "enabled-sources") {
            val output: String =
                xdlGradlew(
                        "tasks",
                        "--all",
                        "-P",
                        "${HubdleProperties.Logging.Enabled}=true",
                        "-P",
                        "HUBDLE_CONFIG_DOCUMENTATION_ENABLED=false",
                        "--no-scan",
                    )
                    .output
            output.shouldContain(
                lifecycle(HubdleConfigAnalysisReaction.NAME) { "Feature 'analysis' enabled on ':'" }
            )
            output.shouldContain(
                lifecycle(HubdleKotlinReaction.NAME) { "Feature 'kotlin' enabled on ':'" }
            )
            output.shouldNotContain(
                lifecycle(HubdleConfigDocumentationReaction.NAME) {
                    "Feature 'documentation' enabled on ':'"
                }
            )
        }
    }

    @Test
    fun `GIVEN a project WHEN hubdle is disabled THEN no feature is applied`() {
        hubdleDeclarativeTest(sandboxPath = "hubdle-disabled") {
            val output: String =
                xdlGradlew(
                        "tasks",
                        "--all",
                        "-P",
                        "${HubdleProperties.Logging.Enabled}=true",
                        "--no-scan",
                    )
                    .output
            output.shouldNotContain(
                lifecycle(HubdleReaction.NAME) { "Feature 'hubdle' enabled on ':'" }
            )
            output.shouldNotContain(
                lifecycle(HubdleConfigAnalysisReaction.NAME) { "Feature 'analysis' enabled on ':'" }
            )
            output.shouldNotContain(
                lifecycle(HubdleKotlinReaction.NAME) { "Feature 'kotlin' enabled on ':'" }
            )
            output.shouldNotContain("fixChecks")
        }
    }

    private fun hubdleDeclarativeTest(sandboxPath: String, test: TestKitTest) {
        gradleTestKitTest(sandboxPath = sandboxPath) {
            val classpath: String = pluginClasspath.joinToString { file ->
                "'${file.invariantSeparatorsPath}'"
            }
            projectDir
                .resolve(SETTINGS_CLASSPATH_INIT_SCRIPT)
                .writeText(
                    """
                    |beforeSettings { settings ->
                    |    settings.buildscript.dependencies.add("classpath", files([$classpath]))
                    |}
                    """
                        .trimMargin()
                )
            with(test) { execute() }
        }
    }

    private fun GradleRunner.xdlGradlew(vararg arguments: String): BuildResult =
        gradlew(
            "--init-script",
            projectDir.resolve(SETTINGS_CLASSPATH_INIT_SCRIPT).path,
            *arguments,
        )
}

private const val SETTINGS_CLASSPATH_INIT_SCRIPT: String = "settings-classpath.init.gradle"
