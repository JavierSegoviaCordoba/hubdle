package hubdle.declarative.config.analysis.sonar

import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.XdlGradleTestKitTest
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

class HubdleDeclarativeConfigAnalysisSonarTest : XdlGradleTestKitTest() {

    @Test
    fun `GIVEN a project WHEN hubdle config analysis sonar is enabled THEN sonar feature is applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-analysis-sonar/basic") {
            xdlGradlew(
                    "buildEnvironment",
                    "-P",
                    "${HubdleProperties.Logging.Enabled}=true",
                    "--no-scan",
                )
                .output
                .shouldContainInOrder(
                    lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" },
                    lifecycle("config") { "Feature 'config' enabled on ':'" },
                    lifecycle("analysis") { "Feature 'analysis' enabled on ':'" },
                    lifecycle("sonar") { "Feature 'sonar' enabled on ':'" },
                )
        }
    }

    @Test
    fun `GIVEN a project WHEN hubdle disabled THEN sonar feature is not applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-analysis-sonar/hubdle-disabled") {
            xdlGradlew(
                    "buildEnvironment",
                    "-P",
                    "${HubdleProperties.Logging.Enabled}=true",
                    "--no-scan",
                )
                .output
                .shouldNotContain(lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" })
                .shouldNotContain(lifecycle("config") { "Feature 'config' enabled on ':'" })
                .shouldNotContain(lifecycle("analysis") { "Feature 'analysis' enabled on ':'" })
                .shouldNotContain(lifecycle("sonar") { "Feature 'sonar' enabled on ':'" })
        }
    }
}
