package com.javiersc.hubdle.project.config.publishing

import com.javiersc.hubdle.project.extensions.config.publishing.isSignificantSemver
import com.javiersc.hubdle.project.extensions.config.publishing.tasks.checkIsSemver
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test

internal class CheckIsSemverTest {

    @Test
    fun `significant versions`() {
        isSignificantSemver("1.0.0").shouldBeTrue()
        isSignificantSemver("9.8.3-alpha.4").shouldBeTrue()
        isSignificantSemver("1.0.0.1+abc").shouldBeFalse()
    }

    @Test
    fun `a version that is not semver can not be published`() {
        val exception: IllegalStateException =
            shouldThrow<IllegalStateException> {
                checkIsSemver(
                    version = NON_SEMVER,
                    versionIsSignificant = false,
                    publishNonSemver = false,
                    hasPublishToMavenLocalTest = false,
                )
            }
        exception.message.shouldContain(
            "Only semantic versions can be published (current: 1.0.0.1+abc)"
        )
    }

    @Test
    fun `a version that is not semver can be published to maven local test or if it is forced`() {
        checkIsSemver(
            version = NON_SEMVER,
            versionIsSignificant = false,
            publishNonSemver = true,
            hasPublishToMavenLocalTest = false,
        )
        checkIsSemver(
            version = NON_SEMVER,
            versionIsSignificant = false,
            publishNonSemver = false,
            hasPublishToMavenLocalTest = true,
        )
    }

    @Test
    fun `a semver version can be published`() {
        checkIsSemver(
            version = "1.0.0",
            versionIsSignificant = true,
            publishNonSemver = false,
            hasPublishToMavenLocalTest = false,
        )
    }

    private companion object {
        const val NON_SEMVER: String = "1.0.0.1+abc"
    }
}
