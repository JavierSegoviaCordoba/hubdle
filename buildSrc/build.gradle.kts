import com.javiersc.gradle.extensions.version.catalogs.artifact

plugins { //
    `kotlin-dsl`
}

repositories {
    maven(url = "https://maven-central.storage-download.googleapis.com/maven2") {
        mavenContent { releasesOnly() }
    }
    mavenCentral()
}

dependencies {
    compileOnly(hubdle.plugins.javiersc.semver.artifact)

    compileOnly(hubdle.javiersc.gradle.extensions)
}
