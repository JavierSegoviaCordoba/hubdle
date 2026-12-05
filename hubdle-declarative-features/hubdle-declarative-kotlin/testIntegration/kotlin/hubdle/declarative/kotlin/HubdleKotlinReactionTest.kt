package hubdle.declarative.kotlin

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.kotlin.dsl.HubdleKotlin
import hubdle.platform.dsl.Hubdle
import hubdle.platform.featureNode
import hubdle.platform.reactionScope
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleKotlinReactionTest : GradleProjectTest() {

    @Test
    fun `kotlin is enabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val kotlin: HubdleKotlin = HubdleKotlin.from(featureNode(), providers)

            kotlin.isEffectivelyEnabled(this, reactionScope(hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `kotlin is disabled when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val kotlin: HubdleKotlin = HubdleKotlin.from(featureNode("enabled" to false), providers)

            kotlin.isEffectivelyEnabled(this, reactionScope(hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `kotlin is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to false), providers)
            val kotlin: HubdleKotlin = HubdleKotlin.from(featureNode("enabled" to true), providers)

            kotlin.isEffectivelyEnabled(this, reactionScope(hubdle)).shouldBeFalse()
        }
    }
}
