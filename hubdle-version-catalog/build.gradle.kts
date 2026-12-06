import com.javiersc.gradle.properties.extensions.getStringProperty
import com.javiersc.gradle.version.GradleVersion
import com.javiersc.hubdle.logic.kotlinVersion
import com.javiersc.hubdle.logic.mapIfKotlinVersionIsProvided
import com.javiersc.hubdle.logic.semverStage

val isPublishToMavenLocalTest: Boolean =
    gradle.startParameter.taskNames.contains("publishToMavenLocalTest")

hubdle {
    config {
        analysis()
        coverage()
        documentation { //
            changelog()
        }
        publishing {
            maven {
                repositories { //
                    mavenLocalTest()
                }
            }
        }
        versioning {
            semver {
                tagPrefix.set(if (!isPublishToMavenLocalTest) "c" else "")
                val hasSameTagPrefix =
                    getStringProperty("semver.tagPrefix").orNull == tagPrefix.get()
                val mappedKotlinVersion: String = kotlinVersion.get()
                if (mappedKotlinVersion.isNotBlank() && hasSameTagPrefix) {
                    val stage: String = semverStage.get()
                    mapVersion { gradleVersion: GradleVersion ->
                        gradleVersion.mapIfKotlinVersionIsProvided(mappedKotlinVersion, stage)
                    }
                }
            }
        }
    }

    gradle {
        versionCatalogs {
            catalog {
                toml(rootDir.resolve("gradle/hubdle.libs.versions.toml"))
                if (kotlinVersion.get().isNotBlank()) {
                    version("jetbrains-kotlin", kotlinVersion.get())
                }
            }
        }
    }
}
