package com.javiersc.hubdle.project.config.testing

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.hubdle.hubdle.gradle.plugin.HubdleGradlePluginProjectData
import java.io.File
import org.junit.jupiter.api.Test

internal class SharedTestKitDirTest : GradleTestKitTest() {

    @Test
    fun `test tasks share the TestKit directory`() {
        gradleTestKitTest("config/testing/shared-testkit-dir") {
            val hubdleTomlDestination =
                projectDir.resolve("gradle/hubdle.libs.versions.toml").apply {
                    parentFile.mkdirs()
                    createNewFile()
                }
            File(HubdleGradlePluginProjectData.RootDirAbsolutePath)
                .resolve("gradle/hubdle.libs.versions.toml")
                .copyTo(target = hubdleTomlDestination, overwrite = true)
            withArguments("test", "--no-scan").build()
        }
    }
}
