package hubdle.declarative.config.documentation.readme

import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.XdlGradleTestKitTest
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

class HubdleDeclarativeConfigDocumentationReadmeTest : XdlGradleTestKitTest() {

    @Test
    fun `GIVEN a project WHEN hubdle config documentation readme is enabled THEN readme feature is applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-documentation-readme/basic") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldContainInOrder(
                    lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" },
                    lifecycle("config") { "Feature 'config' enabled on ':'" },
                    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" },
                    lifecycle("readme") { "Feature 'readme' enabled on ':'" },
                )
        }
    }

    @Test
    fun `GIVEN a project WHEN hubdle disabled THEN readme feature is not applied`() {
        xdlGradleTestKitTest(sandboxPath = "hubdle-config-documentation-readme/hubdle-disabled") {
            xdlGradlew("build", "-P", "${HubdleProperties.Logging.Enabled}=true", "--no-scan")
                .output
                .shouldNotContain(lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" })
                .shouldNotContain(lifecycle("config") { "Feature 'config' enabled on ':'" })
                .shouldNotContain(
                    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" }
                )
                .shouldNotContain(lifecycle("readme") { "Feature 'readme' enabled on ':'" })
        }
    }
}
