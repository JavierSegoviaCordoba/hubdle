package hubdle.declarative.config.testing

import com.sun.management.OperatingSystemMXBean
import hubdle.declarative.config.testing.dsl.TestingOptions as TestingOptionsData
import java.io.File
import java.lang.management.ManagementFactory
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.testing.Test
import org.gradle.process.CommandLineArgumentProvider

internal data class Testing(
    val options: TestingOptions,
    val maxParallelForks: Int = defaultMaxParallelForks,
    val showStandardStreams: Boolean = true,
    val sharedTestKitDir: Boolean = true,
)

internal enum class TestingOptions {
    JUnit,
    JUnitPlatform,
    TestNG,
}

internal fun TestingOptionsData.toTestingOptions(): TestingOptions =
    when (this) {
        TestingOptionsData.junit -> TestingOptions.JUnit
        TestingOptionsData.junitPlatform -> TestingOptions.JUnitPlatform
        TestingOptionsData.testNG -> TestingOptions.TestNG
    }

internal val Project.defaultTestingOptions: TestingOptions
    get() =
        if (ANDROID_PLUGIN_IDS.any(pluginManager::hasPlugin)) TestingOptions.JUnit
        else TestingOptions.JUnitPlatform

internal fun Project.configureTesting(
    testingProvider: Provider<Testing>,
    log: (message: () -> String) -> Unit,
) {
    pluginManager.apply(BasePlugin::class.java)
    pluginManager.apply(TEST_LOGGER_PLUGIN_ID)
    val testKitDir: File = gradle.gradleUserHomeDir.resolve(TEST_KIT_DIR_NAME)
    tasks.withType(Test::class.java).configureEach { task: Test ->
        val testing: Testing = testingProvider.get()
        task.testLogging.showStandardStreams = testing.showStandardStreams
        task.maxParallelForks = testing.maxParallelForks
        if (testing.sharedTestKitDir) {
            task.jvmArgumentProviders.add(TestKitDirArgumentProvider(testKitDir))
        }
        when (testing.options) {
            TestingOptions.JUnit -> task.useJUnit()
            TestingOptions.JUnitPlatform -> task.useJUnitPlatform()
            TestingOptions.TestNG -> task.useTestNG()
        }
        log { "Task '${task.path}' configured with $testing" }
    }
}

private class TestKitDirArgumentProvider(@get:Internal val testKitDir: File) :
    CommandLineArgumentProvider {

    override fun asArguments(): Iterable<String> =
        listOf("-Dorg.gradle.testkit.dir=${testKitDir.absolutePath}")
}

internal val defaultMaxParallelForks: Int
    get() {
        val processors: Int = Runtime.getRuntime().availableProcessors()
        val forksByProcessors: Int = (processors + 1) / 2
        val operatingSystem: OperatingSystemMXBean =
            ManagementFactory.getOperatingSystemMXBean() as OperatingSystemMXBean
        val memoryGib: Double = operatingSystem.totalMemorySize / BYTES_PER_GIB
        val forksByMemory: Int = ((memoryGib - RESERVED_MEMORY_GIB) / MEMORY_PER_FORK_GIB).toInt()
        return minOf(forksByProcessors, forksByMemory, MAX_DEFAULT_FORKS).coerceAtLeast(1)
    }

private val ANDROID_PLUGIN_IDS: List<String> =
    listOf("com.android.application", "com.android.library")
private const val TEST_LOGGER_PLUGIN_ID: String = "com.adarshr.test-logger"
private const val TEST_KIT_DIR_NAME: String = "testkit"
private const val BYTES_PER_GIB: Double = 1024.0 * 1024.0 * 1024.0
private const val RESERVED_MEMORY_GIB: Double = 4.0
private const val MEMORY_PER_FORK_GIB: Double = 2.5
private const val MAX_DEFAULT_FORKS: Int = 4
