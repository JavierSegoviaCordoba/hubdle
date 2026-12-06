import com.javiersc.gradle.properties.extensions.getStringProperty

plugins { //
    alias(hubdle.plugins.javiersc.hubdle)
}

val isGradlePlugin = getStringProperty("semver.tagPrefix").orNull == "p"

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
    val shouldRun: Boolean = isGradlePlugin
    onlyIf { _: Task -> shouldRun }
}

tasks.named("addChangelogItem").configure {
    val shouldRun: Boolean = isGradlePlugin
    onlyIf { _: Task -> shouldRun }
}
