package hubdle.declarative

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.platform.dsl.Hubdle
import hubdle.platform.featureNode
import hubdle.platform.reactionScope
import hubdle.platform.tasks.lifecycle.FixChecksTask
import hubdle.platform.tasks.lifecycle.GenerateTask
import hubdle.platform.tasks.lifecycle.TestsTask
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContainAnyOf
import kotlin.test.Test
import org.gradle.api.Task

internal class HubdleReactionTest : GradleProjectTest() {

    @Test
    fun `hubdle applies the base plugin and registers the lifecycle tasks`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)

            HubdleReaction().on(hubdle, this, reactionScope())

            pluginManager.hasPlugin(BASE_PLUGIN_ID).shouldBeTrue()
            tasks.names.shouldContainAll(HUBDLE_TASK_NAMES)
        }
    }

    @Test
    fun `hubdle check depends on tests and assemble depends on generate`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)

            HubdleReaction().on(hubdle, this, reactionScope())

            tasks.getByName("check").dependencyNames().shouldContainAll(TestsTask.NAME)
            tasks.getByName("assemble").dependencyNames().shouldContainAll(GenerateTask.NAME)
        }
    }

    @Test
    fun `hubdle does nothing when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to false), providers)

            HubdleReaction().on(hubdle, this, reactionScope())

            pluginManager.hasPlugin(BASE_PLUGIN_ID).shouldBeFalse()
            tasks.names.shouldNotContainAnyOf(HUBDLE_TASK_NAMES)
        }
    }
}

private fun Task.dependencyNames(): List<String> =
    taskDependencies.getDependencies(this).map(Task::getName)

private const val BASE_PLUGIN_ID: String = "base"

private val HUBDLE_TASK_NAMES: List<String> =
    listOf(FixChecksTask.NAME, GenerateTask.NAME, TestsTask.NAME, "prepareKotlinIdeaImport")
