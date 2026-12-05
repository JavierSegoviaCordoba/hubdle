package hubdle.declarative.config.analysis

import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.XdlGradleTestKitTest
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

class HubdleDeclarativeConfigAnalysisTest : XdlGradleTestKitTest() {

    @Test
    fun `GIVEN a project WHEN hubdle config analysis is enabled THEN analysis feature is applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-analysis/basic") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldContainInOrder(
                    lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" },
                    lifecycle("config") { "Feature 'config' enabled on ':'" },
                    lifecycle("analysis") { "Feature 'analysis' enabled on ':'" },
                )
        }
    }

    @Test
    fun `GIVEN a project WHEN hubdle config analysis is enabled and hubdle disabled THEN analysis feature is not applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-analysis/hubdle-disabled") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldNotContain(lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" })
                .shouldNotContain(lifecycle("config") { "Feature 'config' enabled on ':'" })
                .shouldNotContain(lifecycle("analysis") { "Feature 'analysis' enabled on ':'" })
        }
    }
}
