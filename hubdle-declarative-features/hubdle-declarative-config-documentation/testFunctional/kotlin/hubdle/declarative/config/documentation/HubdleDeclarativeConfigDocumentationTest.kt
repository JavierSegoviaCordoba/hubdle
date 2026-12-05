package hubdle.declarative.config.documentation

import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.XdlGradleTestKitTest
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

class HubdleDeclarativeConfigDocumentationTest : XdlGradleTestKitTest() {

    @Test
    fun `GIVEN a project WHEN hubdle config documentation is enabled THEN documentation feature is applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-documentation/basic") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldContainInOrder(
                    lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" },
                    lifecycle("config") { "Feature 'config' enabled on ':'" },
                    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" },
                )
        }
    }

    @Test
    fun `GIVEN a project WHEN hubdle config documentation is enabled and hubdle disabled THEN documentation feature is not applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-documentation/hubdle-disabled") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldNotContain(lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" })
                .shouldNotContain(lifecycle("config") { "Feature 'config' enabled on ':'" })
                .shouldNotContain(
                    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" }
                )
        }
    }
}
