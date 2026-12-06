import com.javiersc.gradle.properties.extensions.getStringProperty
import org.gradle.api.provider.Provider

plugins { //
    alias(hubdle.plugins.javiersc.hubdle)
}

val isGradlePlugin: Provider<Boolean> =
    getStringProperty("semver.tagPrefix")
        .map { tagPrefix: String -> tagPrefix == "p" }
        .orElse(false)

hubdle {
    config {
        analysis()
        binaryCompatibilityValidator()
        coverage()
        documentation {
            api()
            changelog()
            readme { //
                badges()
            }
            site()
        }
    }
}

tasks.named("patchChangelog").configure {
    val shouldRun: Provider<Boolean> = isGradlePlugin
    onlyIf { _: Task -> shouldRun.get() }
}

tasks.named("addChangelogItem").configure {
    val shouldRun: Provider<Boolean> = isGradlePlugin
    onlyIf { _: Task -> shouldRun.get() }
}
