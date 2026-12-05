package hubdle.declarative

import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.XdlGradleTestKitTest
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleDeclarativeTest : XdlGradleTestKitTest() {

    @Test
    fun `GIVEN a project WHEN hubdle is applied AND logging is enabled THEN hubdle declarative logs are printed`() {
        xdlGradleTestKitTest(sandboxPath = "main-hubdle") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldContainInOrder(
                    lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" },
                    lifecycle("hubdle") { "Registering 'fixChecks' task" },
                    lifecycle("hubdle") { "Registering 'generate' task" },
                    lifecycle("hubdle") { "Registering 'tests' task" },
                    lifecycle("hubdle") { "Registering 'prepareKotlinIdeaImport' task" },
                )
        }
    }

    @Test
    fun `GIVEN a project WHEN features are enabled from properties THEN only those features are applied`() {
        xdlGradleTestKitTest(sandboxPath = "enabled-sources") {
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
            output.shouldContain(lifecycle("analysis") { "Feature 'analysis' enabled on ':'" })
            output.shouldContain(lifecycle("kotlin") { "Feature 'kotlin' enabled on ':'" })
            output.shouldNotContain(
                lifecycle("documentation") {
                    "Feature 'documentation' enabled on ':'"
                }
            )
        }
    }
}
