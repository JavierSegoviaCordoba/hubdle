package hubdle.declarative.kotlin

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.kotlin.dsl.HubdleKotlin
import hubdle.platform.dsl.Hubdle
import hubdle.platform.reactionScope
import hubdle.platform.xdlNode
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleKotlinReactionTest : GradleProjectTest() {

    @Test
    fun `kotlin is disabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val kotlin: HubdleKotlin = HubdleKotlin.from(xdlNode(), providers)

            kotlin.isEffectivelyEnabled(reactionScope(hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `kotlin is enabled when it is enabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val kotlin: HubdleKotlin = HubdleKotlin.from(xdlNode("enabled" to true), providers)

            kotlin.isEffectivelyEnabled(reactionScope(hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `kotlin is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode("enabled" to false), providers)
            val kotlin: HubdleKotlin = HubdleKotlin.from(xdlNode("enabled" to true), providers)

            kotlin.isEffectivelyEnabled(reactionScope(hubdle)).shouldBeFalse()
        }
    }
}
