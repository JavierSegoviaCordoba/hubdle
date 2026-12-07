package hubdle.declarative.kotlin.features.atomicfu

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesAtomicfuTest {

    @Test
    fun `GIVEN jvmIrTransformation WHEN building THEN the atomics are transformed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/atomicfu")
        val output: String = build(projectDir)
        output.shouldContain(ATOMICFU_ENABLED_LOG)
        output.shouldContain(transformationsLog(jvm = true))
        projectDir.counterClass.shouldContain(FIELD_UPDATER)
    }

    @Test
    fun `GIVEN atomicfu WHEN building THEN the atomics are not transformed by default`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/atomicfu-default")
        build(projectDir).shouldContain(transformationsLog(jvm = false))
        projectDir.counterClass.shouldNotContain(FIELD_UPDATER)
    }

    @Test
    fun `GIVEN atomicfu disabled WHEN building THEN the plugin is not applied`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/atomicfu-disabled")
        build(projectDir).shouldNotContain(ATOMICFU_ENABLED_LOG)
        projectDir.counterClass.shouldNotContain(FIELD_UPDATER)
    }

    @Test
    fun `GIVEN jvmIrTransformation and android library WHEN building THEN atomics are transformed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/atomicfu-android-library")
        build(projectDir).shouldContain(transformationsLog(jvm = true))
        projectDir.androidClass("com/kotlin/jvm/Counter.class").shouldContain(FIELD_UPDATER)
    }
}

private const val BASE_PATH: String = "kotlin/features/atomicfu"

private const val FIELD_UPDATER: String = "java/util/concurrent/atomic/AtomicIntegerFieldUpdater"

private val ATOMICFU_ENABLED_LOG: String =
    lifecycle("atomicfu") { "Feature 'atomicfu' enabled on ':'" }

private fun transformationsLog(jvm: Boolean): String =
    lifecycle("atomicfu") {
        "Project ':' transforms atomicfu with jsIrTransformation=false, " +
            "jvmIrTransformation=$jvm, nativeIrTransformation=false"
    }

private val File.counterClass: String
    get() =
        resolve("build/classes/kotlin/main/com/kotlin/jvm/Counter.class")
            .readBytes()
            .toString(Charsets.ISO_8859_1)

private fun build(projectDir: File): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            "build",
            "-Phubdle.logging.enabled=true",
        )
        .output

private fun File.androidClass(path: String): String =
    resolve("build/intermediates")
        .walkTopDown()
        .first { file: File -> file.invariantSeparatorsPath.endsWith(path) }
        .readBytes()
        .toString(Charsets.ISO_8859_1)
