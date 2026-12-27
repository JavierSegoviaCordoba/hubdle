package com.javiersc.hubdle.project.extensions.config.testing

import com.gradle.develocity.agent.gradle.test.TestRetryConfiguration
import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.FUNCTIONAL_TEST
import com.javiersc.hubdle.project.extensions._internal.INTEGRATION_TEST
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.hubdleConfig
import com.javiersc.hubdle.project.extensions.kotlin.android.hubdleAndroidAny
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.hubdleKotlinMultiplatform
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.sun.management.OperatingSystemMXBean
import java.io.File
import java.lang.management.ManagementFactory
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskCollection
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.develocity
import org.gradle.kotlin.dsl.withType
import org.gradle.process.CommandLineArgumentProvider

@HubdleDslMarker
public abstract class HubdleConfigTestingExtension @Inject constructor(project: Project) :
    HubdleConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { true }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleConfig)

    public val options: Property<Options> = property {
        if (hasAndroid.get()) Options.JUnit else Options.JUnitPlatform
    }

    public val maxParallelForks: Property<Int> = property { defaultMaxParallelForks }

    @HubdleDslMarker
    public fun maxParallelForks(forks: Int) {
        maxParallelForks.set(forks)
    }

    /**
     * Runs several test classes at the same time in each process, if the tests use JUnit Jupiter.
     * The tests of a class still run one by one. The functional and integration tests are left out,
     * as each one can start its own Gradle build.
     */
    public val parallelClasses: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun parallelClasses(enabled: Boolean = true) {
        parallelClasses.set(enabled)
    }

    @HubdleDslMarker
    public fun retry(action: Action<TestRetryConfiguration>) {
        lazyConfigurable {
            tasks.withType<Test>().configureEach { test ->
                action.execute(test.develocity.testRetry)
            }
        }
    }

    public val showStandardStreams: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun showStandardStreams(enabled: Boolean = true) {
        showStandardStreams.set(enabled)
    }

    public val sharedTestKitDir: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun sharedTestKitDir(enabled: Boolean = true) {
        sharedTestKitDir.set(enabled)
    }

    @HubdleDslMarker
    public fun test(action: Action<Test>) {
        lazyConfigurable {
            project.tasks.withType<Test>().configureEach { test -> action.execute(test) }
        }
    }

    override fun Project.defaultConfiguration() {
        pluginManager.apply(BasePlugin::class)

        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.AdarshrTestLogger)

        lazyConfigurable {
            val testKitDir: File = gradle.gradleUserHomeDir.resolve(TEST_KIT_DIR_NAME)
            val testTasks: TaskCollection<Test> = tasks.withType<Test>()
            testTasks.configureEach { task ->
                task.testLogging.showStandardStreams = showStandardStreams.get()
                task.maxParallelForks = maxParallelForks.get()
                if (sharedTestKitDir.get()) {
                    task.jvmArgumentProviders.add(TestKitDirArgumentProvider(testKitDir))
                }

                val isJupiter: Boolean = options.get() == Options.JUnitPlatform
                val startsBuilds: Boolean = task.name in setOf(FUNCTIONAL_TEST, INTEGRATION_TEST)
                if (parallelClasses.get() && isJupiter && !startsBuilds) {
                    val threads: Int = threadsPerFork(maxParallelForks.get())
                    task.jvmArgumentProviders.add(ParallelClassesArgumentProvider(threads))
                }

                when (options.get()) {
                    Options.JUnit -> task.useJUnit()
                    Options.JUnitPlatform -> task.useJUnitPlatform()
                    Options.TestNG -> task.useTestNG()
                    else -> task.useJUnit()
                }
            }
        }
    }

    public enum class Options {
        JUnit,
        JUnitPlatform,
        TestNG,
    }
}

private const val TEST_KIT_DIR_NAME = "testkit"

private const val BYTES_PER_GIB: Double = 1024.0 * 1024.0 * 1024.0
private const val RESERVED_MEMORY_GIB: Double = 4.0
private const val MEMORY_PER_FORK_GIB: Double = 2.5
private const val MAX_DEFAULT_FORKS: Int = 4

private val defaultMaxParallelForks: Int
    get() {
        val processors: Int = Runtime.getRuntime().availableProcessors()
        val forksByProcessors: Int = (processors + 1) / 2
        val operatingSystem: OperatingSystemMXBean =
            ManagementFactory.getOperatingSystemMXBean() as OperatingSystemMXBean
        val memoryGib: Double = operatingSystem.totalMemorySize / BYTES_PER_GIB
        val forksByMemory: Int = ((memoryGib - RESERVED_MEMORY_GIB) / MEMORY_PER_FORK_GIB).toInt()
        return minOf(forksByProcessors, forksByMemory, MAX_DEFAULT_FORKS).coerceAtLeast(1)
    }

private fun threadsPerFork(forks: Int): Int =
    (Runtime.getRuntime().availableProcessors() / forks.coerceAtLeast(1)).coerceAtLeast(1)

/** The [threads] are internal, so the build cache is shared by computers with other processors. */
private class ParallelClassesArgumentProvider(@get:Internal val threads: Int) :
    CommandLineArgumentProvider {

    override fun asArguments(): Iterable<String> =
        listOf(
            "-Djunit.jupiter.execution.parallel.enabled=true",
            "-Djunit.jupiter.execution.parallel.mode.default=same_thread",
            "-Djunit.jupiter.execution.parallel.mode.classes.default=concurrent",
            "-Djunit.jupiter.execution.parallel.config.strategy=fixed",
            "-Djunit.jupiter.execution.parallel.config.fixed.parallelism=$threads",
        )
}

private class TestKitDirArgumentProvider(@get:Internal val testKitDir: File) :
    CommandLineArgumentProvider {

    override fun asArguments(): Iterable<String> =
        listOf("-Dorg.gradle.testkit.dir=${testKitDir.absolutePath}")
}

private val HubdleConfigTestingExtension.hasAndroid: Property<Boolean>
    get() = property {
        hubdleAndroidAny.any { it.isFullEnabled.get() } ||
            hubdleKotlinMultiplatform.isFullEnabled.get()
    }

internal val HubdleEnableableExtension.hubdleTesting: HubdleConfigTestingExtension
    get() = getHubdleExtension()

internal val Project.hubdleTesting: HubdleConfigTestingExtension
    get() = getHubdleExtension()
