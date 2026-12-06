import com.javiersc.hubdle.logic.kotlinVersion
import com.javiersc.hubdle.logic.mapKotlinVersion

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
                if (isPublishToMavenLocalTest) tagPrefix.set("")
                else {
                    tagPrefix.set("c")
                    mapKotlinVersion("c", ::mapVersion, defaultTagPrefix = "")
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
