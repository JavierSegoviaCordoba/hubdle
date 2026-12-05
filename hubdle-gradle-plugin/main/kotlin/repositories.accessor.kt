import com.javiersc.hubdle.settings.HubdleSettingsDslMarker
import java.io.File
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.kotlin.dsl.maven

public const val JetBrainsComposeDevRepo: String = "https://packages.jetbrains.team/maven/p/cmp/dev"

public const val JetBrainsKotlinBootstrapRepo: String =
    "https://packages.jetbrains.team/maven/p/kt/bootstrap"

public const val JetBrainsKotlinDevRepo: String = "https://packages.jetbrains.team/maven/p/kt/dev"

public const val SonatypeSnapshotsRepo: String =
    "https://oss.sonatype.org/content/repositories/snapshots"

public sealed interface GoogleMavenCentralMirror {
    public val url: String

    public data object US : GoogleMavenCentralMirror {
        override val url: String = "https://maven-central.storage-download.googleapis.com/maven2"
    }

    public data object EU : GoogleMavenCentralMirror {
        override val url: String = "https://maven-central-eu.storage-download.googleapis.com/maven2"
    }

    public data object Asia : GoogleMavenCentralMirror {
        override val url: String =
            "https://maven-central-asia.storage-download.googleapis.com/maven2"
    }

    public data class Other(override val url: String) : GoogleMavenCentralMirror
}

@HubdleSettingsDslMarker
public fun RepositoryHandler.sonatypeSnapshot(action: MavenArtifactRepository.() -> Unit = {}) {
    maven(SonatypeSnapshotsRepo, action)
}

@HubdleSettingsDslMarker
public fun RepositoryHandler.googleMavenCentral(
    mirror: GoogleMavenCentralMirror = GoogleMavenCentralMirror.US,
    action: MavenArtifactRepository.() -> Unit = {},
) {
    maven(mirror.url) {
        name = "GoogleMavenCentral"
        mavenContent { content -> content.releasesOnly() }
        action(this)
    }
}

@HubdleSettingsDslMarker
public fun RepositoryHandler.jetbrainsKotlinBootstrap(
    action: MavenArtifactRepository.() -> Unit = {}
) {
    maven(JetBrainsKotlinBootstrapRepo, action)
}

@HubdleSettingsDslMarker
public fun RepositoryHandler.jetbrainsComposeDev(action: MavenArtifactRepository.() -> Unit = {}) {
    maven(JetBrainsComposeDevRepo, action)
}

@HubdleSettingsDslMarker
public fun RepositoryHandler.mavenLocalTest(action: MavenArtifactRepository.() -> Unit = {}) {
    val userHome = File(System.getProperty("user.home"))
    maven(url = userHome.resolve("mavenLocalTest/repository").toURI()) {
        name = "mavenLocalTest"
        action(this)
    }
}

@HubdleSettingsDslMarker
public fun RepositoryHandler.mavenLocalBuildTest(action: MavenArtifactRepository.() -> Unit = {}) {
    val workingDir = File(System.getProperty("user.dir"))
    maven(url = workingDir.resolve("build/mavenLocalBuildTest/repository").toURI()) {
        name = "mavenLocalBuildTest"
        action(this)
    }
}
