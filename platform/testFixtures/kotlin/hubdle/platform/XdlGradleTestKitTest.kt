package hubdle.platform

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.gradle.testkit.test.extensions.TestKitTest
import java.io.File
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner

abstract class XdlGradleTestKitTest : GradleTestKitTest() {

    fun xdlGradleTestKitTest(sandboxPath: String, test: TestKitTest) {
        gradleTestKitTest(sandboxPath = sandboxPath) {
            val classpath: String = pluginClasspath.joinToString { file: File ->
                "'${file.invariantSeparatorsPath}'"
            }
            settingsClasspathInitScript.writeText(
                """
                |beforeSettings { settings ->
                |    settings.buildscript.dependencies.add("classpath", files([$classpath]))
                |}
                """
                    .trimMargin()
            )
            with(test) { execute() }
        }
    }

    fun GradleRunner.xdlGradlew(vararg arguments: String): BuildResult =
        gradlew("--init-script", settingsClasspathInitScript.path, *arguments)

    fun GradleRunner.xdlGradlewArgumentsFromTXT(): BuildResult =
        gradlewArgumentFromTXT("--init-script", settingsClasspathInitScript.path)

    private val GradleRunner.settingsClasspathInitScript: File
        get() = projectDir.resolve(SETTINGS_CLASSPATH_INIT_SCRIPT)
}

private const val SETTINGS_CLASSPATH_INIT_SCRIPT: String = "settings-classpath.init.gradle"
