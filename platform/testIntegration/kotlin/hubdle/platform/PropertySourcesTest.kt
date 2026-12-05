package hubdle.platform

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.platform.dsl.Enabled
import hubdle.platform.dsl.Hubdle
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.GradleException
import org.gradle.api.Project

internal class PropertySourcesTest : GradleProjectTest() {

    @Test
    fun `property names with dots, underscores and any case are the same property`() {
        propertyNameVariants("foo.bar.baz")
            .shouldContainAll("foo.bar.baz", "FOO.BAR.BAZ", "foo_bar_baz", "FOO_BAR_BAZ")
    }

    @Test
    fun `camel case words are separated by underscores in uppercase property names`() {
        propertyNameVariants("hubdle.repositories.google.mavenCentral")
            .shouldContainAll(
                "hubdle.repositories.google.mavenCentral",
                "hubdle_repositories_google_mavenCentral",
                "HUBDLE.REPOSITORIES.GOOGLE.MAVEN_CENTRAL",
                "HUBDLE_REPOSITORIES_GOOGLE_MAVEN_CENTRAL",
            )
    }

    @Test
    fun `underscores inside a segment are the same as dots`() {
        propertyNameVariants("foo.bar_baz").shouldContainAll("foo.bar.baz", "FOO_BAR_BAZ")
    }

    @Test
    fun `a gradle property is found with any of its names`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(GRADLE_PROPERTIES, "HUBDLE_TEST_UPPERCASE=found")

            findGradleProperty("hubdle.test.uppercase").shouldBe("found")
        }
    }

    @Test
    fun `local properties have precedence over gradle properties`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(GRADLE_PROPERTIES, "hubdle.test.local=gradle")
            writeFile(LOCAL_PROPERTIES, "hubdle.test.local=local")

            findGradleProperty("hubdle.test.local").shouldBe("local")
        }
    }

    @Test
    fun `command line properties have precedence over local properties`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(LOCAL_PROPERTIES, "hubdle.test.command.line=local")
            gradle.startParameter.projectProperties =
                mapOf("HUBDLE_TEST_COMMAND_LINE" to "command-line")

            findGradleProperty("hubdle.test.command.line").shouldBe("command-line")
        }
    }

    @Test
    fun `an environment variable is found in the dot env file`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(DOT_ENV, "# comment\nexport HUBDLE_TEST_DOT_ENV=\"found\"")

            findEnvironmentVariable("hubdle.test.dot.env").shouldBe("found")
            findGradleProperty("hubdle.test.dot.env").shouldBeNull()
        }
    }

    @Test
    fun `local properties have precedence over the dot env file`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(LOCAL_PROPERTIES, "hubdle.test.both=local")
            writeFile(DOT_ENV, "HUBDLE_TEST_BOTH=dot-env")

            findPropertyOrEnvironmentVariable("hubdle.test.both", "hubdle.test.both")
                .shouldBe("local")
        }
    }

    @Test
    fun `the exact name wins when the same source has several names`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(GRADLE_PROPERTIES, "hubdle.test.exact=exact\nHUBDLE_TEST_EXACT=variant")

            findGradleProperty("hubdle.test.exact").shouldBe("exact")
        }
    }

    @Test
    fun `different values for several names in the same source fail`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(GRADLE_PROPERTIES, "hubdle_test_conflict=one\nHUBDLE_TEST_CONFLICT=two")

            shouldThrow<GradleException> { findGradleProperty("hubdle.test.conflict") }
        }
    }

    @Test
    fun `a missing gradle property uses the enabled value of the record`() {
        gradleProjectTest(name = "sandbox-project") {
            val enabled: Enabled =
                Enabled.from(
                    xdlBranchNode(
                        "GradleProperty",
                        "value" to "hubdle.test.missing",
                        "enabled" to true,
                    ),
                    providers,
                )

            isEnabled(enabled).shouldBeTrue()
        }
    }

    @Test
    fun `a gradle property sets the enabled value`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(GRADLE_PROPERTIES, "hubdle.test.enabled=false")
            val enabled: Enabled =
                Enabled.from(
                    xdlBranchNode(
                        "GradleProperty",
                        "value" to "hubdle.test.enabled",
                        "enabled" to true,
                    ),
                    providers,
                )

            isEnabled(enabled).shouldBeFalse()
        }
    }

    @Test
    fun `an invalid boolean value fails`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(GRADLE_PROPERTIES, "hubdle.test.invalid=yes")
            val enabled: Enabled =
                Enabled.from(
                    xdlBranchNode(
                        "GradleProperty",
                        "value" to "hubdle.test.invalid",
                        "enabled" to true,
                    ),
                    providers,
                )

            shouldThrow<GradleException> { isEnabled(enabled) }
        }
    }

    @Test
    fun `the enabled property of a feature overrides its value`() {
        gradleProjectTest(name = "sandbox-project") {
            writeFile(LOCAL_PROPERTIES, "HUBDLE_ENABLED=false")
            val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to true), providers)

            hubdle.isEffectivelyEnabled(this).shouldBeFalse()
        }
    }
}

private fun Project.writeFile(name: String, content: String) {
    projectDir.resolve(name).writeText(content)
}

private const val GRADLE_PROPERTIES: String = "gradle.properties"
private const val LOCAL_PROPERTIES: String = "local.properties"
private const val DOT_ENV: String = ".env"
