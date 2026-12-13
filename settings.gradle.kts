import com.javiersc.gradle.properties.extensions.getBooleanProperty

pluginManagement {
    fun prop(name: String): String? =
        providers.gradleProperty(name).orNull?.takeIf(String::isNotBlank)
    val itselfVersionFromProp: String? = prop("itselfVersion")?.dropWhile { it.isLetter() }
    val itselfVersion: String =
        itselfVersionFromProp
            ?: file("$rootDir/gradle/hubdle.libs.versions.toml")
                .readLines()
                .first { it.startsWith("javiersc-hubdle") }
                .split("\"")[1]

    val kotlinVersionFromProp: String? = prop("kotlinVersion")
    val kotlinVersion: String? = kotlinVersionFromProp

    repositories {
        google {
            mavenContent {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        maven(url = "https://maven-central.storage-download.googleapis.com/maven2") {
            mavenContent { releasesOnly() }
        }
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://packages.jetbrains.team/maven/p/kt/bootstrap")

        if (itselfVersionFromProp != null) {
            mavenLocal()
        }
    }

    plugins { //
        id("com.javiersc.hubdle") version itselfVersion
        if (kotlinVersion != null) id("org.jetbrains.kotlin.jvm") version kotlinVersion apply false
    }
}

plugins { //
    id("com.javiersc.hubdle")
}

hubdleSettings {
    autoInclude {
        val sandboxEnabled = getBooleanProperty("sandbox.enabled").orNull == true
        if (!sandboxEnabled) excludedBuilds("sandbox")

        // TODO: Hubdle Declarative is being migrated, and the current one will be removed
        excludes(
            "hubdle-declarative",
            "hubdle-declarative-features:hubdle-declarative-config",
            "hubdle-declarative-features:hubdle-declarative-config-analysis",
            "hubdle-declarative-features:hubdle-declarative-config-analysis-sonar",
            "hubdle-declarative-features:hubdle-declarative-config-documentation",
            "hubdle-declarative-features:hubdle-declarative-config-documentation-readme",
            "hubdle-declarative-features:hubdle-declarative-config-documentation-readme-badges",
            "hubdle-declarative-features:hubdle-declarative-kotlin",
            "platform",
        )
    }
    catalog.isEnabled.set(false)
    coverage()
}

fun prop(name: String): String? = providers.gradleProperty(name).orNull?.takeIf(String::isNotBlank)

// BuildFetch remote build cache: `cache:readonly` token locally (`~/.gradle/gradle.properties`),
// `cache:readwrite` token in CI (secret), so only CI pushes
val buildFetchToken: String? =
    providers
        .environmentVariable("BUILDFETCH_GRADLE_REMOTE_CACHE_TOKEN")
        .orElse(providers.gradleProperty("BUILDFETCH_GRADLE_REMOTE_CACHE_TOKEN"))
        .orNull
        ?.takeIf(String::isNotBlank)

buildCache {
    remote<HttpBuildCache> {
        url = uri("https://cache.eu-central-a.buildfetch.com/a39Ud9/gradle/")
        credentials {
            username = "token-auth"
            password = buildFetchToken
        }
        isEnabled = buildFetchToken != null
        isPush = providers.environmentVariable("CI").isPresent
    }
}

val itselfVersion: String? = prop("itselfVersion")?.dropWhile { it.isLetter() }
val kotlinVersion: String? = prop("kotlinVersion")

dependencyResolutionManagement {
    repositories {
        if (itselfVersion != null) {
            mavenLocal()
        }
    }

    gradle.settingsEvaluated {
        versionCatalogs {
            removeIf { it.name == "hubdle" }
            create("hubdle") {
                if (itselfVersion != null) {
                    version("javiersc-hubdle", itselfVersion)
                }
                if (kotlinVersion != null) {
                    version("jetbrains-kotlin", kotlinVersion)
                }
                from(files(rootDir.resolve("gradle/hubdle.libs.versions.toml")))
            }
        }
    }
}
