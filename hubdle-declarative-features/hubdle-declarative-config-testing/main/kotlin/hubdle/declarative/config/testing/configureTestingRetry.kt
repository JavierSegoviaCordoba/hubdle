package hubdle.declarative.config.testing

import com.gradle.develocity.agent.gradle.test.DevelocityTestConfiguration
import com.gradle.develocity.agent.gradle.test.TestRetryConfiguration
import hubdle.declarative.config.testing.dsl.HubdleTestingRetry
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test

internal fun Project.configureTestingRetry(
    retry: HubdleTestingRetry,
    log: (message: () -> String) -> Unit,
) {
    val maxRetries: Int = retry.maxRetries().get()
    val maxFailures: Int = retry.maxFailures().get()
    val failOnPassedAfterRetry: Boolean = retry.failOnPassedAfterRetry().get()
    val includeClasses: List<String> = retry.includeClasses().orNull.orEmpty()
    val excludeClasses: List<String> = retry.excludeClasses().orNull.orEmpty()
    val includeAnnotationClasses: List<String> = retry.includeAnnotationClasses().orNull.orEmpty()
    val excludeAnnotationClasses: List<String> = retry.excludeAnnotationClasses().orNull.orEmpty()
    tasks.withType(Test::class.java).configureEach { task: Test ->
        val develocity: DevelocityTestConfiguration =
            task.extensions.findByType(DevelocityTestConfiguration::class.java)
                ?: throw GradleException(
                    "Hubdle `testing.retry` needs the Develocity plugin, enable it with " +
                        "`settings { hubdle { buildScan { } } }` in `settings.gradle.xdl`"
                )
        val testRetry: TestRetryConfiguration = develocity.testRetry
        testRetry.maxRetries.set(maxRetries)
        testRetry.maxFailures.set(maxFailures)
        testRetry.failOnPassedAfterRetry.set(failOnPassedAfterRetry)
        testRetry.filter.includeClasses.addAll(includeClasses)
        testRetry.filter.excludeClasses.addAll(excludeClasses)
        testRetry.filter.includeAnnotationClasses.addAll(includeAnnotationClasses)
        testRetry.filter.excludeAnnotationClasses.addAll(excludeAnnotationClasses)
        log { "Task '${task.path}' retries the failed tests up to $maxRetries times" }
    }
}
